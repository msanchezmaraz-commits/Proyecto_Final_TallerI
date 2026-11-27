package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.request.TipoRequestDTO;
import com.uajms.biblioteca.dto.response.TipoResponseDTO;
import com.uajms.biblioteca.dto.response.PageResponseDTO;
import com.uajms.biblioteca.service.ITipoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * B-8 Gestion de Tipos del PDF v4. Pueden entrar los roles ADMINISTRADOR y BIBLIOTECARIO
 * (ver SecurityConfig: /api/biblioteca/**).
 */
@RestController
@RequestMapping("/api/biblioteca/tipos")
public class TipoController {

    @Autowired
    private ITipoService service;

    /** [1] Filtro por nombre (Enter), [2] estado (1 Activos / 0 Bajas / vacio Todos), [3] paginador (10 por pagina). */
    @GetMapping
    public ResponseEntity<PageResponseDTO<TipoResponseDTO>> listar(
            @RequestParam(required = false) String filtro,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(service.listar(filtro, estado, page, size));
    }

    @GetMapping("/{codtipo}")
    public ResponseEntity<TipoResponseDTO> obtener(@PathVariable Integer codtipo) {
        return ResponseEntity.ok(service.obtener(codtipo));
    }

    // Boton verde "+" -> B-8.1 Adicionar Tipos
    @PostMapping
    public ResponseEntity<TipoResponseDTO> crear(@Valid @RequestBody TipoRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(dto));
    }

    // Icono Modificar (lapiz) -> B-8.2 Modificar Datos de Tipos de Texto
    @PutMapping("/{codtipo}")
    public ResponseEntity<TipoResponseDTO> actualizar(@PathVariable Integer codtipo,
                                                       @Valid @RequestBody TipoRequestDTO dto) {
        return ResponseEntity.ok(service.actualizar(codtipo, dto));
    }

    // Icono Eliminar (B): baja logica, NO borra la fila
    @DeleteMapping("/{codtipo}")
    public ResponseEntity<Void> anular(@PathVariable Integer codtipo) {
        service.anular(codtipo);
        return ResponseEntity.noContent().build();
    }

    // Icono Habilitar (H)
    @PutMapping("/{codtipo}/habilitar")
    public ResponseEntity<Void> habilitar(@PathVariable Integer codtipo) {
        service.habilitar(codtipo);
        return ResponseEntity.noContent().build();
    }
}
