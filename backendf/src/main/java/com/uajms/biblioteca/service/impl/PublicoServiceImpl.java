package com.uajms.biblioteca.service.impl;

import com.uajms.biblioteca.dto.response.PageResponseDTO;
import com.uajms.biblioteca.dto.response.PublicoFiltrosDTO;
import com.uajms.biblioteca.dto.response.PublicoTextoDTO;
import com.uajms.biblioteca.exception.ResourceNotFoundException;
import com.uajms.biblioteca.service.IComboService;
import com.uajms.biblioteca.service.IPublicoService;
import com.uajms.biblioteca.util.PaginacionJdbc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** B-20 Busquedas de ejemplares digitales (pantalla por defecto del sitio, sin login) y B-20.1 visor. */
@Service
public class PublicoServiceImpl implements IPublicoService {

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private IComboService comboService;

    @Value("${app.documentos.dir:documentos}")
    private String dirDocumentos;

    private static final String SELECT =
            "SELECT t.codt, t.titulo, e.nombre AS editorial, t.fechapub, a.nombre AS area, ti.nombre AS tipo, "
          + "(SELECT STRING_AGG(TRIM(CONCAT(au.nombre, ' ', COALESCE(au.ap, ''), ' ', COALESCE(au.am, ''))), ', ' ORDER BY au.ap, au.nombre) "
          + " FROM escriben es JOIN autores au ON au.coda = es.coda WHERE es.codt = t.codt) AS autores ";

    // Solo textos activos que tienen documento digital
    private static final String FROM =
            "FROM textos t JOIN areas a ON a.coda = t.coda JOIN editoriales e ON e.code = t.code "
          + "JOIN tipotex tt ON tt.codt = t.codt JOIN tipos ti ON ti.codtipo = tt.codtipo "
          + "WHERE t.estado = 1 AND tt.docum IS NOT NULL ";

    private static final RowMapper<PublicoTextoDTO> MAPPER = (rs, n) -> new PublicoTextoDTO(
            rs.getInt("codt"), rs.getString("titulo"), rs.getString("autores"), rs.getString("editorial"),
            PaginacionJdbc.leerFecha(rs, "fechapub"), rs.getString("area"), rs.getString("tipo"));

    @Override
    @Transactional(readOnly = true)
    public PublicoFiltrosDTO filtros() {
        return new PublicoFiltrosDTO(comboService.areas(), comboService.editoriales(), comboService.tipos(true));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<PublicoTextoDTO> buscar(String titulo, String autor, Integer coda, Integer code,
                                                   Integer codtipo, int page, int size) {
        StringBuilder where = new StringBuilder(FROM);
        List<Object> params = new ArrayList<>();

        if (titulo != null && !titulo.isBlank()) {
            where.append("AND LOWER(t.titulo) LIKE ? ");
            params.add(PaginacionJdbc.like(titulo));
        }
        if (autor != null && !autor.isBlank()) {
            where.append("AND EXISTS (SELECT 1 FROM escriben es JOIN autores au ON au.coda = es.coda WHERE es.codt = t.codt "
                       + "AND LOWER(CONCAT(au.nombre, ' ', COALESCE(au.ap, ''), ' ', COALESCE(au.am, ''))) LIKE ?) ");
            params.add(PaginacionJdbc.like(autor));
        }
        if (coda != null) { where.append("AND t.coda = ? "); params.add(coda); }
        if (code != null) { where.append("AND t.code = ? "); params.add(code); }
        if (codtipo != null) { where.append("AND tt.codtipo = ? "); params.add(codtipo); }

        return PaginacionJdbc.consultar(jdbc, SELECT, where.toString(), params, "t.titulo, t.codt", page, size, MAPPER);
    }

    @Override
    @Transactional(readOnly = true)
    public PublicoTextoDTO obtener(Integer codt) {
        List<PublicoTextoDTO> r = jdbc.query(SELECT + FROM + "AND t.codt = ?", MAPPER, codt);
        if (r.isEmpty()) {
            throw new ResourceNotFoundException("Ejemplar digital no encontrado: " + codt);
        }
        return r.get(0);
    }

    @Override
    @Transactional(readOnly = true)
    public Path documento(Integer codt) {
        List<String> nombre = jdbc.queryForList(
                "SELECT tt.docum FROM textos t JOIN tipotex tt ON tt.codt = t.codt "
              + "WHERE t.codt = ? AND t.estado = 1 AND tt.docum IS NOT NULL", String.class, codt);
        if (nombre.isEmpty()) {
            throw new ResourceNotFoundException("El texto no tiene documento digital");
        }
        Path dir = Path.of(dirDocumentos).toAbsolutePath().normalize();
        Path archivo = dir.resolve(nombre.get(0)).normalize();
        if (!archivo.startsWith(dir) || !Files.exists(archivo)) {
            throw new ResourceNotFoundException("No se encontro el archivo del documento en el servidor");
        }
        return archivo;
    }
}
