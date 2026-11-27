package com.uajms.biblioteca.service.impl;

import com.uajms.biblioteca.dto.request.EjemplarCreateDTO;
import com.uajms.biblioteca.dto.request.EjemplarUpdateDTO;
import com.uajms.biblioteca.dto.response.EjemplarResponseDTO;
import com.uajms.biblioteca.dto.response.PageResponseDTO;
import com.uajms.biblioteca.exception.ResourceNotFoundException;
import com.uajms.biblioteca.service.IEjemplarService;
import com.uajms.biblioteca.util.PaginacionJdbc;
import com.uajms.biblioteca.util.SesionUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/** B-11 Gestion de Ejemplares: tabla EJEMPLARES (PER_RESP = quien lo registro, PER_ANULA = quien lo dio de baja). */
@Service
public class EjemplarServiceImpl implements IEjemplarService {

    @Autowired
    private JdbcTemplate jdbc;

    private static final RowMapper<EjemplarResponseDTO> MAPPER = (rs, n) -> new EjemplarResponseDTO(
            rs.getInt("codinv"), rs.getInt("disponible"), rs.getInt("estado"), rs.getInt("codt"),
            rs.getString("per_resp"), rs.getString("per_anula"));

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<EjemplarResponseDTO> listar(Integer codt, Integer estado, int page, int size) {
        StringBuilder where = new StringBuilder("FROM ejemplares WHERE codt = ? ");
        List<Object> params = new ArrayList<>();
        params.add(codt);
        if (estado != null) {
            where.append("AND estado = ? ");
            params.add(estado);
        }
        return PaginacionJdbc.consultar(jdbc,
                "SELECT codinv, disponible, estado, codt, per_resp, per_anula",
                where.toString(), params, "codinv", page, size, MAPPER);
    }

    @Override
    @Transactional
    public EjemplarResponseDTO crear(EjemplarCreateDTO dto) {
        Integer existe = jdbc.queryForObject("SELECT COUNT(*) FROM textos WHERE codt = ? AND estado = 1", Integer.class, dto.codt());
        if (existe == null || existe == 0) {
            throw new IllegalArgumentException("El texto no existe o esta dado de baja");
        }
        validarInventarioLibre(dto.codinv());

        jdbc.update("INSERT INTO ejemplares (codinv, disponible, estado, codt, per_resp) VALUES (?, 1, 1, ?, ?)",
                dto.codinv(), dto.codt(), SesionUtil.loginActual());
        return obtener(dto.codinv());
    }

    /** B-11.2: cambia el numero de inventario (las tablas de prestamo/devolucion se actualizan en cascada). */
    @Override
    @Transactional
    public EjemplarResponseDTO modificarInventario(Integer codinv, EjemplarUpdateDTO dto) {
        obtener(codinv);
        if (!codinv.equals(dto.nuevoCodinv())) {
            validarInventarioLibre(dto.nuevoCodinv());
            jdbc.update("UPDATE ejemplares SET codinv = ? WHERE codinv = ?", dto.nuevoCodinv(), codinv);
        }
        return obtener(dto.nuevoCodinv());
    }

    @Override
    @Transactional
    public void anular(Integer codinv) {
        EjemplarResponseDTO e = obtener(codinv);
        if (e.disponible() == 0) {
            throw new IllegalArgumentException("El ejemplar " + codinv + " esta prestado y no se puede dar de baja");
        }
        jdbc.update("UPDATE ejemplares SET estado = 0, per_anula = ? WHERE codinv = ?", SesionUtil.loginActual(), codinv);
    }

    @Override
    @Transactional
    public void habilitar(Integer codinv) {
        obtener(codinv);
        jdbc.update("UPDATE ejemplares SET estado = 1, per_anula = NULL WHERE codinv = ?", codinv);
    }

    private EjemplarResponseDTO obtener(Integer codinv) {
        List<EjemplarResponseDTO> r = jdbc.query(
                "SELECT codinv, disponible, estado, codt, per_resp, per_anula FROM ejemplares WHERE codinv = ?", MAPPER, codinv);
        if (r.isEmpty()) {
            throw new ResourceNotFoundException("Ejemplar no encontrado: " + codinv);
        }
        return r.get(0);
    }

    // El nro. de inventario no se puede repetir: se le comunica al usuario
    private void validarInventarioLibre(Integer codinv) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM ejemplares WHERE codinv = ?", Integer.class, codinv);
        if (n != null && n > 0) {
            throw new IllegalArgumentException("El numero de inventario " + codinv + " ya esta registrado");
        }
    }
}
