package com.uajms.biblioteca.util;

import com.uajms.biblioteca.dto.response.PrestamoResponseDTO;
import org.springframework.jdbc.core.RowMapper;

/** Consulta y mapeo compartidos de MPRESTAMO (pantallas B-12 y B-13). */
public final class PrestamoSql {

    private PrestamoSql() {}

    public static final String SELECT =
            "SELECT mp.codp, mp.fecha, mp.ci, " + PaginacionJdbc.nombreCompleto("p") + " AS estudiante, "
          + "mp.fini, mp.ffin, mp.tipopres, mp.estado, "
          + "(SELECT COUNT(*) FROM dprestamo x WHERE x.codp = mp.codp) AS cantidad, "
          + "(SELECT COUNT(*) FROM dprestamo x WHERE x.codp = mp.codp AND x.estado = 1) AS pendientes, "
          + PaginacionJdbc.nombreCompleto("pu") + " AS registrado ";

    public static final String FROM =
            "FROM mprestamo mp JOIN datos d ON d.ci = mp.ci JOIN personas p ON p.codper = d.codper "
          + "JOIN usuarios u ON u.login = mp.login JOIN personas pu ON pu.codper = u.codper ";

    public static final RowMapper<PrestamoResponseDTO> MAPPER = (rs, n) -> new PrestamoResponseDTO(
            rs.getInt("codp"), PaginacionJdbc.leerFecha(rs, "fecha"), rs.getString("ci"), rs.getString("estudiante"),
            PaginacionJdbc.leerFecha(rs, "fini"), PaginacionJdbc.leerFecha(rs, "ffin"), rs.getInt("tipopres"),
            rs.getInt("estado"), rs.getInt("cantidad"), rs.getInt("pendientes"), rs.getString("registrado"), null);
}
