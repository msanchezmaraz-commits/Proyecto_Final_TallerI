package com.uajms.biblioteca.service.impl;

import com.uajms.biblioteca.dto.request.DevolucionRequestDTO;
import com.uajms.biblioteca.dto.response.DetalleDevolucionDTO;
import com.uajms.biblioteca.dto.response.DevolucionResponseDTO;
import com.uajms.biblioteca.dto.response.PageResponseDTO;
import com.uajms.biblioteca.dto.response.PrestamoResponseDTO;
import com.uajms.biblioteca.exception.ResourceNotFoundException;
import com.uajms.biblioteca.service.IDevolucionService;
import com.uajms.biblioteca.util.PaginacionJdbc;
import com.uajms.biblioteca.util.PrestamoSql;
import com.uajms.biblioteca.util.SesionUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * B-13 Gestion Devoluciones y B-14 Anulacion de Devoluciones: tablas MDEVOL, DDEVOL y el estado de
 * DPRESTAMO (1 = prestado, 0 = devuelto) y EJEMPLARES.DISPONIBLE (1 = libre, 0 = ocupado).
 */
@Service
public class DevolucionServiceImpl implements IDevolucionService {

    @Autowired
    private JdbcTemplate jdbc;

    private static final RowMapper<DevolucionResponseDTO> DEV_MAPPER = (rs, n) -> new DevolucionResponseDTO(
            rs.getInt("codd"), PaginacionJdbc.leerFecha(rs, "fecha"), rs.getInt("codp"),
            rs.getString("estudiante"), rs.getInt("estado"));

    // ------------------------------------------------------------ B-13

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<PrestamoResponseDTO> listarPrestamos(String fechaIni, String fechaFin, String estudiante,
                                                                String nro, String situacion, int page, int size) {
        StringBuilder where = new StringBuilder("WHERE mp.estado = 1 ");
        List<Object> params = new ArrayList<>();

        LocalDate ini = PaginacionJdbc.fecha(fechaIni);
        LocalDate fin = PaginacionJdbc.fecha(fechaFin);
        if (ini != null) { where.append("AND mp.fecha >= ? "); params.add(ini); }
        if (fin != null) { where.append("AND mp.fecha <= ? "); params.add(fin); }
        if (estudiante != null && !estudiante.isBlank()) {
            where.append("AND LOWER(" + PaginacionJdbc.nombreCompleto("p") + ") LIKE ? ");
            params.add(PaginacionJdbc.like(estudiante));
        }
        // [5] busqueda por numero (de prestamo o de inventario)
        if (nro != null && !nro.isBlank()) {
            where.append("AND (CAST(mp.codp AS TEXT) = ? OR EXISTS (SELECT 1 FROM dprestamo z WHERE z.codp = mp.codp AND CAST(z.codinv AS TEXT) = ?)) ");
            params.add(nro.trim());
            params.add(nro.trim());
        }
        // [4] Prestados / Devueltos
        if ("D".equalsIgnoreCase(situacion)) {
            where.append("AND NOT EXISTS (SELECT 1 FROM dprestamo z WHERE z.codp = mp.codp AND z.estado = 1) "
                       + "AND EXISTS (SELECT 1 FROM dprestamo z WHERE z.codp = mp.codp) ");
        } else {
            where.append("AND EXISTS (SELECT 1 FROM dprestamo z WHERE z.codp = mp.codp AND z.estado = 1) ");
        }

        return PaginacionJdbc.consultar(jdbc, PrestamoSql.SELECT, PrestamoSql.FROM + where, params,
                "mp.codp DESC", page, size, PrestamoSql.MAPPER);
    }

    @Override
    @Transactional
    public Integer registrar(DevolucionRequestDTO dto) {
        Integer activo = jdbc.queryForObject("SELECT COUNT(*) FROM mprestamo WHERE codp = ? AND estado = 1", Integer.class, dto.codp());
        if (activo == null || activo == 0) {
            throw new IllegalArgumentException("El prestamo no existe o esta dado de baja");
        }

        Integer codd = jdbc.queryForObject(
                "INSERT INTO mdevol (fecha, estado, login, codp) VALUES (?, 1, ?, ?) RETURNING codd",
                Integer.class, LocalDate.now(), SesionUtil.loginActual(), dto.codp());

        for (Integer codinv : new LinkedHashSet<>(dto.codinvs())) {
            int filas = jdbc.update("UPDATE dprestamo SET estado = 0 WHERE codp = ? AND codinv = ? AND estado = 1",
                    dto.codp(), codinv);
            if (filas == 0) {
                throw new IllegalArgumentException("El ejemplar " + codinv + " no esta pendiente de devolucion en este prestamo");
            }
            jdbc.update("INSERT INTO ddevol (codd, codinv) VALUES (?, ?)", codd, codinv);
            jdbc.update("UPDATE ejemplares SET disponible = 1 WHERE codinv = ?", codinv);
        }
        return codd;
    }

    // ------------------------------------------------------------ B-14

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<DevolucionResponseDTO> listarDevoluciones(String fechaIni, String fechaFin, String estudiante,
                                                                     Integer estado, int page, int size) {
        StringBuilder where = new StringBuilder("WHERE 1 = 1 ");
        List<Object> params = new ArrayList<>();

        LocalDate ini = PaginacionJdbc.fecha(fechaIni);
        LocalDate fin = PaginacionJdbc.fecha(fechaFin);
        if (ini != null) { where.append("AND md.fecha >= ? "); params.add(ini); }
        if (fin != null) { where.append("AND md.fecha <= ? "); params.add(fin); }
        if (estudiante != null && !estudiante.isBlank()) {
            where.append("AND LOWER(" + PaginacionJdbc.nombreCompleto("p") + ") LIKE ? ");
            params.add(PaginacionJdbc.like(estudiante));
        }
        if (estado != null) { where.append("AND md.estado = ? "); params.add(estado); }

        String from = "FROM mdevol md JOIN mprestamo mp ON mp.codp = md.codp JOIN datos d ON d.ci = mp.ci "
                    + "JOIN personas p ON p.codper = d.codper " + where;
        return PaginacionJdbc.consultar(jdbc,
                "SELECT md.codd, md.fecha, md.codp, " + PaginacionJdbc.nombreCompleto("p") + " AS estudiante, md.estado",
                from, params, "md.codd DESC", page, size, DEV_MAPPER);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DetalleDevolucionDTO> detalle(Integer codd) {
        return jdbc.query(
                "SELECT dd.codinv, t.titulo FROM ddevol dd JOIN ejemplares e ON e.codinv = dd.codinv "
              + "JOIN textos t ON t.codt = e.codt WHERE dd.codd = ? ORDER BY dd.codinv",
                (rs, n) -> new DetalleDevolucionDTO(rs.getInt("codinv"), rs.getString("titulo")), codd);
    }

    // Anula la devolucion y vuelve a registrar los ejemplares como pendientes por devolver
    @Override
    @Transactional
    public void anular(Integer codd) {
        List<int[]> cab = jdbc.query("SELECT estado, codp FROM mdevol WHERE codd = ? FOR UPDATE",
                (rs, n) -> new int[]{rs.getInt("estado"), rs.getInt("codp")}, codd);
        if (cab.isEmpty()) {
            throw new ResourceNotFoundException("Devolucion no encontrada: " + codd);
        }
        if (cab.get(0)[0] == 0) {
            throw new IllegalArgumentException("La devolucion ya esta anulada");
        }
        int codp = cab.get(0)[1];

        List<Integer> codinvs = jdbc.queryForList("SELECT codinv FROM ddevol WHERE codd = ?", Integer.class, codd);
        for (Integer codinv : codinvs) {
            Integer libre = jdbc.queryForObject("SELECT disponible FROM ejemplares WHERE codinv = ? FOR UPDATE", Integer.class, codinv);
            if (libre == null || libre != 1) {
                throw new IllegalArgumentException("No se puede anular: el ejemplar " + codinv + " ya fue prestado nuevamente");
            }
        }
        for (Integer codinv : codinvs) {
            jdbc.update("UPDATE dprestamo SET estado = 1 WHERE codp = ? AND codinv = ?", codp, codinv);
            jdbc.update("UPDATE ejemplares SET disponible = 0 WHERE codinv = ?", codinv);
        }
        jdbc.update("UPDATE mdevol SET estado = 0 WHERE codd = ?", codd);
    }
}
