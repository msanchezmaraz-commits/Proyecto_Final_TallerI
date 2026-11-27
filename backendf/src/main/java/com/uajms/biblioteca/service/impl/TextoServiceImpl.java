package com.uajms.biblioteca.service.impl;

import com.uajms.biblioteca.dto.request.TextoRequestDTO;
import com.uajms.biblioteca.dto.response.AutorMiniDTO;
import com.uajms.biblioteca.dto.response.PageResponseDTO;
import com.uajms.biblioteca.dto.response.TextoResponseDTO;
import com.uajms.biblioteca.exception.ResourceNotFoundException;
import com.uajms.biblioteca.service.ITextoService;
import com.uajms.biblioteca.util.PaginacionJdbc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * B-10 Gestion Textos: tablas TEXTOS, ESCRIBEN y TIPOTEX (+ carpeta fisica de documentos digitales).
 * Usa JdbcTemplate (SQL propio) como indica el marco teorico del PDF.
 */
@Service
public class TextoServiceImpl implements ITextoService {

    private static final List<String> EXTENSIONES = List.of(".pdf", ".epub", ".doc", ".docx", ".txt", ".ppt", ".pptx");

    @Autowired
    private JdbcTemplate jdbc;

    @Value("${app.documentos.dir:documentos}")
    private String dirDocumentos;

    private static final String SELECT =
            "SELECT t.codt, t.titulo, t.resumen, t.isbn, t.edicion, t.fechapub, t.estado, t.coda, a.nombre AS area, "
          + "t.code, e.nombre AS editorial, tt.codtipo, ti.nombre AS tipo, ti.sw, tt.docum ";

    private static final String FROM =
            "FROM textos t JOIN areas a ON a.coda = t.coda JOIN editoriales e ON e.code = t.code "
          + "LEFT JOIN tipotex tt ON tt.codt = t.codt LEFT JOIN tipos ti ON ti.codtipo = tt.codtipo ";

    private static final RowMapper<TextoResponseDTO> MAPPER = (rs, n) -> new TextoResponseDTO(
            rs.getInt("codt"), rs.getString("titulo"), rs.getString("resumen"), rs.getString("isbn"),
            (Integer) rs.getObject("edicion"), PaginacionJdbc.leerFecha(rs, "fechapub"), rs.getInt("estado"),
            rs.getInt("coda"), rs.getString("area"), rs.getInt("code"), rs.getString("editorial"),
            (Integer) rs.getObject("codtipo"), rs.getString("tipo"), (Integer) rs.getObject("sw"),
            rs.getString("docum"), null);

    // ---------------------------------------------------------------- listado

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<TextoResponseDTO> listar(String filtro, Integer code, Integer coda, Integer codtipo,
                                                    Integer estado, int page, int size) {
        StringBuilder where = new StringBuilder("WHERE 1 = 1 ");
        List<Object> params = new ArrayList<>();

        if (filtro != null && !filtro.isBlank()) {
            where.append("AND (LOWER(t.titulo) LIKE ? OR EXISTS (SELECT 1 FROM escriben es JOIN autores au ON au.coda = es.coda "
                       + "WHERE es.codt = t.codt AND LOWER(CONCAT(au.nombre, ' ', COALESCE(au.ap, ''), ' ', COALESCE(au.am, ''))) LIKE ?)) ");
            params.add(PaginacionJdbc.like(filtro));
            params.add(PaginacionJdbc.like(filtro));
        }
        if (code != null) { where.append("AND t.code = ? "); params.add(code); }
        if (coda != null) { where.append("AND t.coda = ? "); params.add(coda); }
        if (codtipo != null) { where.append("AND tt.codtipo = ? "); params.add(codtipo); }
        if (estado != null) { where.append("AND t.estado = ? "); params.add(estado); }

        PageResponseDTO<TextoResponseDTO> pagina = PaginacionJdbc.consultar(
                jdbc, SELECT, FROM + where, params, "t.titulo, t.codt", page, size, MAPPER);

        List<TextoResponseDTO> conAutores = new ArrayList<>();
        for (TextoResponseDTO t : pagina.getContent()) {
            conAutores.add(t.withAutores(autoresDe(t.codt())));
        }
        pagina.setContent(conAutores);
        return pagina;
    }

    @Override
    @Transactional(readOnly = true)
    public TextoResponseDTO obtener(Integer codt) {
        List<TextoResponseDTO> lista = jdbc.query(SELECT + FROM + "WHERE t.codt = ?", MAPPER, codt);
        if (lista.isEmpty()) {
            throw new ResourceNotFoundException("Texto no encontrado: " + codt);
        }
        return lista.get(0).withAutores(autoresDe(codt));
    }

    // ---------------------------------------------------------------- crear / modificar

    @Override
    @Transactional
    public TextoResponseDTO crear(TextoRequestDTO dto, MultipartFile archivo) {
        int sw = swDelTipo(dto.codtipo());
        boolean hayArchivo = archivo != null && !archivo.isEmpty();
        if (sw == 1 && !hayArchivo) {
            throw new IllegalArgumentException("Este tipo requiere subir el documento digital");
        }

        Integer codt = jdbc.queryForObject(
                "INSERT INTO textos (titulo, resumen, isbn, edicion, fechapub, estado, coda, code) "
              + "VALUES (?, ?, ?, ?, ?, 1, ?, ?) RETURNING codt",
                Integer.class, dto.titulo().trim(), vacioANull(dto.resumen()), vacioANull(dto.isbn()), dto.edicion(),
                PaginacionJdbc.fecha(dto.fechapub()), dto.coda(), dto.code());

        String docum = (sw == 1 && hayArchivo) ? guardarArchivo(codt, archivo) : null;
        jdbc.update("INSERT INTO tipotex (codt, codtipo, docum) VALUES (?, ?, ?)", codt, dto.codtipo(), docum);
        guardarAutores(codt, dto.idsAutores());
        return obtener(codt);
    }

    @Override
    @Transactional
    public TextoResponseDTO actualizar(Integer codt, TextoRequestDTO dto, MultipartFile archivo) {
        obtener(codt);   // 404 si no existe
        int sw = swDelTipo(dto.codtipo());
        boolean hayArchivo = archivo != null && !archivo.isEmpty();

        // Si el tipo sigue siendo el mismo (y es digital) y no se sube un archivo nuevo, se conserva el anterior
        String docum = null;
        if (sw == 1) {
            if (hayArchivo) {
                docum = guardarArchivo(codt, archivo);
            } else {
                List<String> anterior = jdbc.queryForList(
                        "SELECT docum FROM tipotex WHERE codt = ? AND codtipo = ? AND docum IS NOT NULL",
                        String.class, codt, dto.codtipo());
                if (anterior.isEmpty()) {
                    throw new IllegalArgumentException("Este tipo requiere subir el documento digital");
                }
                docum = anterior.get(0);
            }
        }

        jdbc.update("UPDATE textos SET titulo = ?, resumen = ?, isbn = ?, edicion = ?, fechapub = ?, coda = ?, code = ? "
                  + "WHERE codt = ?",
                dto.titulo().trim(), vacioANull(dto.resumen()), vacioANull(dto.isbn()), dto.edicion(),
                PaginacionJdbc.fecha(dto.fechapub()), dto.coda(), dto.code(), codt);

        jdbc.update("DELETE FROM tipotex WHERE codt = ?", codt);
        jdbc.update("INSERT INTO tipotex (codt, codtipo, docum) VALUES (?, ?, ?)", codt, dto.codtipo(), docum);

        jdbc.update("DELETE FROM escriben WHERE codt = ?", codt);
        guardarAutores(codt, dto.idsAutores());
        return obtener(codt);
    }

    // ---------------------------------------------------------------- baja logica / habilitar

    @Override
    @Transactional
    public void anular(Integer codt) {
        cambiarEstado(codt, 0);
    }

    @Override
    @Transactional
    public void habilitar(Integer codt) {
        cambiarEstado(codt, 1);
    }

    private void cambiarEstado(Integer codt, int estado) {
        int filas = jdbc.update("UPDATE textos SET estado = ? WHERE codt = ?", estado, codt);
        if (filas == 0) {
            throw new ResourceNotFoundException("Texto no encontrado: " + codt);
        }
    }

    // ---------------------------------------------------------------- auxiliares

    private List<AutorMiniDTO> autoresDe(Integer codt) {
        return jdbc.query(
                "SELECT a.coda, TRIM(CONCAT(a.nombre, ' ', COALESCE(a.ap, ''), ' ', COALESCE(a.am, ''))) AS nom "
              + "FROM escriben e JOIN autores a ON a.coda = e.coda WHERE e.codt = ? ORDER BY a.ap, a.nombre",
                (rs, n) -> new AutorMiniDTO(rs.getInt("coda"), rs.getString("nom")), codt);
    }

    private void guardarAutores(Integer codt, List<Integer> ids) {
        if (ids == null) return;
        Set<Integer> unicos = new LinkedHashSet<>(ids);
        for (Integer coda : unicos) {
            if (coda == null) continue;
            jdbc.update("INSERT INTO escriben (coda, codt) VALUES (?, ?)", coda, codt);
        }
    }

    private int swDelTipo(Integer codtipo) {
        List<Integer> r = jdbc.queryForList("SELECT sw FROM tipos WHERE codtipo = ? AND estado = 1", Integer.class, codtipo);
        if (r.isEmpty()) {
            throw new IllegalArgumentException("El tipo seleccionado no existe o esta dado de baja");
        }
        return r.get(0);
    }

    /** Guarda el documento digital en la carpeta de documentos y devuelve el nombre del archivo (va a TIPOTEX.DOCUM). */
    private String guardarArchivo(Integer codt, MultipartFile archivo) {
        String original = archivo.getOriginalFilename() == null ? "documento" : archivo.getOriginalFilename();
        String minuscula = original.toLowerCase();
        if (EXTENSIONES.stream().noneMatch(minuscula::endsWith)) {
            throw new IllegalArgumentException("Formato no permitido. Use: pdf, epub, doc, docx, txt, ppt o pptx");
        }
        String limpio = original.replaceAll("[^A-Za-z0-9._-]", "_");
        if (limpio.length() > 150) {
            limpio = limpio.substring(limpio.length() - 150);
        }
        String nombre = codt + "_" + limpio;

        try {
            Path dir = Path.of(dirDocumentos).toAbsolutePath().normalize();
            Files.createDirectories(dir);
            Path destino = dir.resolve(nombre).normalize();
            if (!destino.startsWith(dir)) {
                throw new IllegalArgumentException("Nombre de archivo invalido");
            }
            try (InputStream in = archivo.getInputStream()) {
                Files.copy(in, destino, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo guardar el documento: " + e.getMessage());
        }
        return nombre;
    }

    private String vacioANull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
