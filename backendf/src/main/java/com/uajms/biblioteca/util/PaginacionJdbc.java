package com.uajms.biblioteca.util;

import com.uajms.biblioteca.dto.response.PageResponseDTO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/** Ayudas comunes para las consultas con JdbcTemplate (paginador, fechas, nombres). */
public final class PaginacionJdbc {

    private PaginacionJdbc() {}

    /**
     * Ejecuta una consulta paginada. "from" incluye los JOIN y el WHERE; "orden" es el ORDER BY (sin la palabra).
     * La pagina es 0-based, igual que PageResponseDTO.
     */
    public static <T> PageResponseDTO<T> consultar(JdbcTemplate jdbc, String select, String from,
                                                   List<Object> params, String orden,
                                                   int page, int size, RowMapper<T> mapper) {
        int tamano = Math.min(Math.max(size, 1), 100);
        int pagina = Math.max(page, 0);

        Long total = jdbc.queryForObject("SELECT COUNT(*) " + from, Long.class, params.toArray());
        long totalElementos = total == null ? 0 : total;

        List<Object> conLimite = new ArrayList<>(params);
        conLimite.add(tamano);
        conLimite.add((long) pagina * tamano);
        List<T> contenido = jdbc.query(select + " " + from + " ORDER BY " + orden + " LIMIT ? OFFSET ?",
                mapper, conLimite.toArray());

        int totalPaginas = (int) Math.ceil(totalElementos / (double) tamano);
        return new PageResponseDTO<>(contenido, pagina, tamano, totalElementos, totalPaginas);
    }

    /** Convierte "2026-11-22" en LocalDate. Vacio o null = null. */
    public static LocalDate fecha(String texto) {
        if (texto == null || texto.isBlank()) return null;
        try {
            return LocalDate.parse(texto.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Fecha invalida: " + texto + " (use el formato aaaa-mm-dd)");
        }
    }

    /** Lee una columna DATE como texto "aaaa-mm-dd" (o null). */
    public static String leerFecha(ResultSet rs, String columna) throws SQLException {
        java.sql.Date d = rs.getDate(columna);
        return d == null ? null : d.toLocalDate().toString();
    }

    /** Texto para filtros LIKE: "%texto%" en minusculas. */
    public static String like(String texto) {
        return "%" + texto.trim().toLowerCase() + "%";
    }

    /** Expresion SQL del nombre completo de una persona (alias de la tabla personas). */
    public static String nombreCompleto(String alias) {
        return "TRIM(CONCAT(" + alias + ".nombre, ' ', COALESCE(" + alias + ".ap, ''), ' ', COALESCE(" + alias + ".am, '')))";
    }
}
