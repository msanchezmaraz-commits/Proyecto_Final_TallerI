package com.uajms.biblioteca.service.impl;

import com.uajms.biblioteca.dto.response.AsignacionItemDTO;
import com.uajms.biblioteca.dto.response.AsignacionPrincipalDTO;
import com.uajms.biblioteca.dto.response.PageResponseDTO;
import com.uajms.biblioteca.exception.ResourceNotFoundException;
import com.uajms.biblioteca.service.IAsignacionService;
import com.uajms.biblioteca.util.PaginacionJdbc;
import com.uajms.biblioteca.util.SesionUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/** Asignaciones B-17 / B-18 / B-19 con JdbcTemplate. Cada check guarda al instante en la tabla intermedia. */
@Service
public class AsignacionServiceImpl implements IAsignacionService {

    @Autowired
    private JdbcTemplate jdbc;

    /** Configuracion SQL de cada pantalla (todo constante: no se arma con datos del usuario). */
    private record Cfg(
            String pSelect, String pFrom, String pOrden, String pExiste, boolean pNumerico,
            String iSelect, String iFrom, String iOrden, String iExiste, boolean iNumerico,
            String colLink, String sqlInsertar, String sqlQuitar) {}

    private Cfg cfg(String tipo) {
        switch (tipo) {
            case "menu-procesos":   // B-17: Menu -> Procesos (MEPRO)
                return new Cfg(
                        "SELECT CAST(m.codm AS TEXT) AS id, m.nombre AS nombre",
                        "FROM menus m WHERE m.estado = 1 AND LOWER(m.nombre) LIKE ?", "m.nombre",
                        "SELECT COUNT(*) FROM menus WHERE codm = ?", true,
                        "SELECT CAST(i.codp AS TEXT) AS id, i.nombre AS nombre, i.enlace AS extra, (l.codp IS NOT NULL) AS asignado",
                        "FROM procesos i LEFT JOIN mepro l ON l.codm = ? AND l.codp = i.codp WHERE i.estado = 1 AND LOWER(i.nombre) LIKE ?",
                        "i.nombre", "SELECT COUNT(*) FROM procesos WHERE codp = ?", true,
                        "l.codp",
                        "INSERT INTO mepro (codm, codp) VALUES (?, ?) ON CONFLICT DO NOTHING",
                        "DELETE FROM mepro WHERE codm = ? AND codp = ?");
            case "rol-menus":       // B-18: Rol -> Menus (ROLME)
                return new Cfg(
                        "SELECT CAST(r.codr AS TEXT) AS id, r.nombre AS nombre",
                        "FROM roles r WHERE r.estado = 1 AND LOWER(r.nombre) LIKE ?", "r.nombre",
                        "SELECT COUNT(*) FROM roles WHERE codr = ?", true,
                        "SELECT CAST(i.codm AS TEXT) AS id, i.nombre AS nombre, '' AS extra, (l.codm IS NOT NULL) AS asignado",
                        "FROM menus i LEFT JOIN rolme l ON l.codr = ? AND l.codm = i.codm WHERE i.estado = 1 AND LOWER(i.nombre) LIKE ?",
                        "i.nombre", "SELECT COUNT(*) FROM menus WHERE codm = ?", true,
                        "l.codm",
                        "INSERT INTO rolme (codr, codm) VALUES (?, ?) ON CONFLICT DO NOTHING",
                        "DELETE FROM rolme WHERE codr = ? AND codm = ?");
            case "usuario-roles":   // B-19: Usuario -> Roles (ROLUSU)
                return new Cfg(
                        "SELECT u.login AS id, CONCAT(" + PaginacionJdbc.nombreCompleto("p") + ", ' (', u.login, ')') AS nombre",
                        "FROM usuarios u JOIN personas p ON p.codper = u.codper WHERE u.estado = 1 "
                      + "AND LOWER(CONCAT(p.nombre, ' ', COALESCE(p.ap, ''), ' ', COALESCE(p.am, ''), ' ', u.login)) LIKE ?",
                        "p.ap, p.nombre, u.login",
                        "SELECT COUNT(*) FROM usuarios WHERE login = ?", false,
                        "SELECT CAST(i.codr AS TEXT) AS id, i.nombre AS nombre, '' AS extra, (l.codr IS NOT NULL) AS asignado",
                        "FROM roles i LEFT JOIN rolusu l ON l.login = ? AND l.codr = i.codr WHERE i.estado = 1 AND LOWER(i.nombre) LIKE ?",
                        "i.nombre", "SELECT COUNT(*) FROM roles WHERE codr = ?", true,
                        "l.codr",
                        "INSERT INTO rolusu (login, codr) VALUES (?, ?) ON CONFLICT DO NOTHING",
                        "DELETE FROM rolusu WHERE login = ? AND codr = ?");
            default:
                throw new ResourceNotFoundException("Tipo de asignacion no valido: " + tipo);
        }
    }

    // Lista izquierda: un solo elemento seleccionable (radio), 10 por pagina
    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<AsignacionPrincipalDTO> principales(String tipo, String filtro, int page, int size) {
        Cfg c = cfg(tipo);
        List<Object> params = new ArrayList<>();
        params.add(PaginacionJdbc.like(filtro == null ? "" : filtro));
        return PaginacionJdbc.consultar(jdbc, c.pSelect(), c.pFrom(), params, c.pOrden(), page, size,
                (rs, n) -> new AsignacionPrincipalDTO(rs.getString("id"), rs.getString("nombre")));
    }

    // Lista derecha: [SI asignados] / [NO asignados] / [Todos]
    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<AsignacionItemDTO> items(String tipo, String id, String filtro, String modo, int page, int size) {
        Cfg c = cfg(tipo);
        existe(c.pExiste(), id, c.pNumerico(), "No se encontro el elemento seleccionado");

        StringBuilder from = new StringBuilder(c.iFrom());
        if ("SI".equalsIgnoreCase(modo)) {
            from.append(" AND ").append(c.colLink()).append(" IS NOT NULL");
        } else if ("NO".equalsIgnoreCase(modo)) {
            from.append(" AND ").append(c.colLink()).append(" IS NULL");
        }

        List<Object> params = new ArrayList<>();
        params.add(valor(id, c.pNumerico()));
        params.add(PaginacionJdbc.like(filtro == null ? "" : filtro));

        return PaginacionJdbc.consultar(jdbc, c.iSelect(), from.toString(), params, c.iOrden(), page, size,
                (rs, n) -> new AsignacionItemDTO(rs.getString("id"), rs.getString("nombre"),
                        rs.getString("extra") == null ? "" : rs.getString("extra"), rs.getBoolean("asignado")));
    }

    // Al marcar / desmarcar un check se guarda internamente en la tabla intermedia
    @Override
    @Transactional
    public void asignar(String tipo, String id, String itemId, boolean asignado) {
        Cfg c = cfg(tipo);
        existe(c.pExiste(), id, c.pNumerico(), "No se encontro el elemento seleccionado");
        existe(c.iExiste(), itemId, c.iNumerico(), "No se encontro el elemento a asignar");

        // Seguridad: un administrador no puede quitarse a si mismo el rol ADMINISTRADOR (se quedaria sin acceso)
        if ("usuario-roles".equals(tipo) && !asignado && id.equals(SesionUtil.loginActual())) {
            List<String> nombre = jdbc.queryForList("SELECT nombre FROM roles WHERE codr = ?", String.class, valor(itemId, true));
            if (!nombre.isEmpty() && "ADMINISTRADOR".equalsIgnoreCase(nombre.get(0))) {
                throw new IllegalArgumentException("No puede quitarse a si mismo el rol ADMINISTRADOR");
            }
        }

        Object p = valor(id, c.pNumerico());
        Object i = valor(itemId, c.iNumerico());
        jdbc.update(asignado ? c.sqlInsertar() : c.sqlQuitar(), p, i);
    }

    private void existe(String sql, String id, boolean numerico, String mensaje) {
        Integer n = jdbc.queryForObject(sql, Integer.class, valor(id, numerico));
        if (n == null || n == 0) {
            throw new ResourceNotFoundException(mensaje);
        }
    }

    private Object valor(String id, boolean numerico) {
        if (!numerico) return id;
        try {
            return Integer.valueOf(id);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Codigo invalido: " + id);
        }
    }
}
