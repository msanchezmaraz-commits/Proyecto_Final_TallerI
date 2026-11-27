package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.request.TextoRequestDTO;
import com.uajms.biblioteca.dto.response.PageResponseDTO;
import com.uajms.biblioteca.dto.response.TextoResponseDTO;
import com.uajms.biblioteca.service.ITextoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * B-10 Gestion Textos. Roles ADMINISTRADOR y BIBLIOTECARIO (/api/biblioteca/**).
 * Crear y modificar reciben multipart: parte "datos" (JSON) y parte opcional "archivo" (documento digital).
 */
@RestController
@RequestMapping("/api/biblioteca/textos")
public class TextoController {

    @Autowired
    private ITextoService service;

    /** [1] filtro (titulo o autor), [2] editorial, [3] area, [4] tipo, [5] estado, [9] paginador (15). */
    @GetMapping
    public ResponseEntity<PageResponseDTO<TextoResponseDTO>> listar(
            @RequestParam(required = false) String filtro,
            @RequestParam(required = false) Integer code,
            @RequestParam(required = false) Integer coda,
            @RequestParam(required = false) Integer codtipo,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size) {
        return ResponseEntity.ok(service.listar(filtro, code, coda, codtipo, estado, page, size));
    }

    @GetMapping("/{codt}")
    public ResponseEntity<TextoResponseDTO> obtener(@PathVariable Integer codt) {
        return ResponseEntity.ok(service.obtener(codt));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TextoResponseDTO> crear(
            @Valid @RequestPart("datos") TextoRequestDTO datos,
            @RequestPart(value = "archivo", required = false) MultipartFile archivo) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(datos, archivo));
    }

    @PutMapping(value = "/{codt}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TextoResponseDTO> actualizar(
            @PathVariable Integer codt,
            @Valid @RequestPart("datos") TextoRequestDTO datos,
            @RequestPart(value = "archivo", required = false) MultipartFile archivo) {
        return ResponseEntity.ok(service.actualizar(codt, datos, archivo));
    }

    @DeleteMapping("/{codt}")
    public ResponseEntity<Void> anular(@PathVariable Integer codt) {
        service.anular(codt);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{codt}/habilitar")
    public ResponseEntity<Void> habilitar(@PathVariable Integer codt) {
        service.habilitar(codt);
        return ResponseEntity.noContent().build();
    }
}
