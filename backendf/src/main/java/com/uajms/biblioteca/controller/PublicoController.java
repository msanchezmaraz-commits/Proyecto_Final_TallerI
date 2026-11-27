package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.response.PageResponseDTO;
import com.uajms.biblioteca.dto.response.PublicoFiltrosDTO;
import com.uajms.biblioteca.dto.response.PublicoTextoDTO;
import com.uajms.biblioteca.service.IPublicoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** B-20 / B-20.1: acceso PUBLICO (sin login), es la presentacion por defecto del sitio. */
@RestController
@RequestMapping("/api/publico")
public class PublicoController {

    @Autowired
    private IPublicoService service;

    // Listas desplegables de la busqueda (areas, editoriales, tipos digitales)
    @GetMapping("/filtros")
    public ResponseEntity<PublicoFiltrosDTO> filtros() {
        return ResponseEntity.ok(service.filtros());
    }

    // Cada parametro es opcional. [Cantidades encontradas] = totalElements
    @GetMapping("/textos")
    public ResponseEntity<PageResponseDTO<PublicoTextoDTO>> buscar(
            @RequestParam(required = false) String titulo,
            @RequestParam(required = false) String autor,
            @RequestParam(required = false) Integer coda,
            @RequestParam(required = false) Integer code,
            @RequestParam(required = false) Integer codtipo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(service.buscar(titulo, autor, coda, code, codtipo, page, size));
    }

    @GetMapping("/textos/{codt}")
    public ResponseEntity<PublicoTextoDTO> obtener(@PathVariable Integer codt) {
        return ResponseEntity.ok(service.obtener(codt));
    }

    // B-20.1: el documento se muestra dentro del navegador (inline)
    @GetMapping("/documentos/{codt}")
    public ResponseEntity<Resource> documento(@PathVariable Integer codt) throws IOException {
        Path archivo = service.documento(codt);
        String tipo = Files.probeContentType(archivo);
        if (tipo == null && archivo.getFileName().toString().toLowerCase().endsWith(".pdf")) {
            tipo = "application/pdf";
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(tipo != null ? tipo : "application/octet-stream"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + archivo.getFileName() + "\"")
                .body(new FileSystemResource(archivo));
    }
}
