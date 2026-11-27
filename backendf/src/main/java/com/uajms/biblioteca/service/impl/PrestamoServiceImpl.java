package com.uajms.biblioteca.service.impl;

import com.uajms.biblioteca.dto.request.PrestamoRequestDTO;
import com.uajms.biblioteca.dto.response.*;
import com.uajms.biblioteca.exception.ResourceNotFoundException;
import com.uajms.biblioteca.service.IPrestamoService;
import com.uajms.biblioteca.util.PaginacionJdbc;
import com.uajms.biblioteca.util.PrestamoSql;
import com.uajms.biblioteca.util.SesionUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * B-12 Gestion Prestamos de Ejemplares: tablas MPRESTAMO y DPRESTAMO.
 * Al prestar, el ejemplar pasa a DISPONIBLE = 0 (ocupado); al anular el prestamo vuelve a quedar libre.
 */
@Service
public class PrestamoServiceImpl implements IPrestamoService {

    @Autowired
    private JdbcTemplate jdbc;

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<PrestamoResponseDTO> listar(String fechaIni, String fechaFin, String estudiante,
                                                       Integer estado, int page, int size) {
        StringBuilder where = new StringBuilder("WHERE 1 = 1 ");
        List<Object> params = new ArrayList<>();

        LocalDate ini = PaginacionJdbc.fecha(fechaIni);
        LocalDate fin = PaginacionJdbc.fecha(fechaFin);
        if (ini != null) { where.append("AND mp.fecha >= ? "); params.add(ini); }
        if (fin != null) { where.append("AND mp.fecha <= ? "); params.add(fin); }
        if (estudiante != null && !estudiante.isBlank()) {
            where.append("AND LOWER(" + PaginacionJdbc.nombreCompleto("p") + ") LIKE ? ");
            params.add(PaginacionJdbc.like(estudiante));
        }
        if (estado != null) { where.append("AND mp.estado = ? "); params.add(estado); }

        return PaginacionJdbc.consultar(jdbc, PrestamoSql.SELECT, PrestamoSql.FROM + where, params,
                "mp.codp DESC", page, size, PrestamoSql.MAPPER);
    }

    @Override
    @Transactional(readOnly = true)
    public PrestamoResponseDTO obtener(Integer codp) {
        List<PrestamoResponseDTO> r = jdbc.query(PrestamoSql.SELECT + PrestamoSql.FROM + "WHERE mp.codp = ?",
                PrestamoSql.MAPPER, codp);
        if (r.isEmpty()) {
            throw new ResourceNotFoundException("Prestamo no encontrado: " + codp);
        }
        return r.get(0).withDetalle(detalle(codp));
    }

    // [6] [7] [8] del detalle: codigo de inventario, titulo y estado (prestado / devuelto)
    @Override
    @Transactional(readOnly = true)
    public List<DetallePrestamoDTO> detalle(Integer codp) {
        return jdbc.query(
                "SELECT d.codinv, t.titulo, d.estado FROM dprestamo d "
              + "JOIN ejemplares e ON e.codinv = d.codinv JOIN textos t ON t.codt = e.codt "
              + "WHERE d.codp = ? ORDER BY d.codinv",
                (rs, n) -> new DetallePrestamoDTO(rs.getInt("codinv"), rs.getString("titulo"), rs.getInt("estado")), codp);
    }

    @Override
    @Transactional
    public PrestamoResponseDTO crear(PrestamoRequestDTO dto) {
        LocalDate fecha = PaginacionJdbc.fecha(dto.fecha());
        LocalDate fini = PaginacionJdbc.fecha(dto.fini());
        LocalDate ffin = PaginacionJdbc.fecha(dto.ffin());
        if (ffin.isBefore(fini)) {
            throw new IllegalArgumentException("La fecha fin no puede ser menor a la fecha de inicio");
        }
        if (dto.tipopres() != 1 && dto.tipopres() != 2) {
            throw new IllegalArgumentException("Tipo de prestamo invalido (1 = Domicilio, 2 = En sala)");
        }
        Integer estudiante = jdbc.queryForObject(
                "SELECT COUNT(*) FROM datos d JOIN personas p ON p.codper = d.codper WHERE d.ci = ? AND p.estado = 1",
                Integer.class, dto.ci());
        if (estudiante == null || estudiante == 0) {
            throw new IllegalArgumentException("El estudiante seleccionado no existe o esta dado de baja");
        }

        Integer codp = jdbc.queryForObject(
                "INSERT INTO mprestamo (fecha, fini, ffin, tipopres, estado, ci, login) VALUES (?, ?, ?, ?, 1, ?, ?) RETURNING codp",
                Integer.class, fecha, fini, ffin, dto.tipopres(), dto.ci(), SesionUtil.loginActual());

        for (Integer codinv : new LinkedHashSet<>(dto.codinvs())) {
            // Bloquea la fila para que dos prestamos simultaneos no tomen el mismo ejemplar
            List<int[]> fila = jdbc.query(
                    "SELECT disponible, estado FROM ejemplares WHERE codinv = ? FOR UPDATE",
                    (rs, n) -> new int[]{rs.getInt("disponible"), rs.getInt("estado")}, codinv);
            if (fila.isEmpty()) {
                throw new IllegalArgumentException("El ejemplar " + codinv + " no existe");
            }
            if (fila.get(0)[1] != 1 || fila.get(0)[0] != 1) {
                throw new IllegalArgumentException("El ejemplar " + codinv + " no esta libre (ya esta prestado o dado de baja)");
            }
            jdbc.update("INSERT INTO dprestamo (codp, codinv, estado) VALUES (?, ?, 1)", codp, codinv);
            jdbc.update("UPDATE ejemplares SET disponible = 0 WHERE codinv = ?", codinv);
        }
        return obtener(codp);
    }

    // B-12.2 Eliminar prestamo (baja logica): los ejemplares que seguian prestados quedan libres
    @Override
    @Transactional
    public void anular(Integer codp) {
        PrestamoResponseDTO p = obtener(codp);
        if (p.estado() == 0) {
            throw new IllegalArgumentException("El prestamo ya esta dado de baja");
        }
        Integer devoluciones = jdbc.queryForObject(
                "SELECT COUNT(*) FROM mdevol WHERE codp = ? AND estado = 1", Integer.class, codp);
        if (devoluciones != null && devoluciones > 0) {
            throw new IllegalArgumentException("El prestamo tiene devoluciones registradas: anule primero las devoluciones");
        }
        jdbc.update("UPDATE ejemplares SET disponible = 1 WHERE codinv IN (SELECT codinv FROM dprestamo WHERE codp = ? AND estado = 1)", codp);
        jdbc.update("UPDATE mprestamo SET estado = 0 WHERE codp = ?", codp);
    }

    // Lista "Seleccionar Estudiante": personas del publico con cedula
    @Override
    @Transactional(readOnly = true)
    public List<EstudianteDTO> estudiantes(String filtro) {
        StringBuilder sql = new StringBuilder(
                "SELECT d.ci, " + PaginacionJdbc.nombreCompleto("p") + " AS nombre FROM datos d "
              + "JOIN personas p ON p.codper = d.codper WHERE p.estado = 1 AND p.tipoper = 'P' ");
        List<Object> params = new ArrayList<>();
        if (filtro != null && !filtro.isBlank()) {
            sql.append("AND (LOWER(" + PaginacionJdbc.nombreCompleto("p") + ") LIKE ? OR d.ci LIKE ?) ");
            params.add(PaginacionJdbc.like(filtro));
            params.add("%" + filtro.trim() + "%");
        }
        sql.append("ORDER BY p.ap, p.nombre LIMIT 300");
        return jdbc.query(sql.toString(), (rs, n) -> new EstudianteDTO(rs.getString("ci"), rs.getString("nombre")), params.toArray());
    }

    // Combos de cada fila del detalle: solo ejemplares LIBRES (no ocupados)
    @Override
    @Transactional(readOnly = true)
    public List<LibreDTO> ejemplaresLibres(String filtro) {
        StringBuilder sql = new StringBuilder(
                "SELECT e.codinv, t.titulo FROM ejemplares e JOIN textos t ON t.codt = e.codt "
              + "WHERE e.estado = 1 AND e.disponible = 1 AND t.estado = 1 ");
        List<Object> params = new ArrayList<>();
        if (filtro != null && !filtro.isBlank()) {
            sql.append("AND (LOWER(t.titulo) LIKE ? OR CAST(e.codinv AS TEXT) LIKE ?) ");
            params.add(PaginacionJdbc.like(filtro));
            params.add("%" + filtro.trim() + "%");
        }
        sql.append("ORDER BY t.titulo, e.codinv LIMIT 500");
        return jdbc.query(sql.toString(), (rs, n) -> new LibreDTO(rs.getInt("codinv"), rs.getString("titulo")), params.toArray());
    }
}
