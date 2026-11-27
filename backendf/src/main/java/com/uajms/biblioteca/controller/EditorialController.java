package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.request.EditorialRequestDTO;
import com.uajms.biblioteca.dto.response.EditorialResponseDTO;
import com.uajms.biblioteca.dto.response.PageResponseDTO;
import com.uajms.biblioteca.service.IEditorialService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * B-7 Gestion Editoriales del PDF v4. Pueden entrar los roles ADMINISTRADOR y BIBLIOTECARIO
 * (ver SecurityConfig: /api/biblioteca/**).
 */
@RestController
@RequestMapping("/api/biblioteca/editoriales")
public class EditorialController {

    @Autowired
    private IEditorialService service;

    /** [1] Filtro por nombre (Enter), [2] estado (1 Activos / 0 Bajas / vacio Todos), [3] paginador (10 por pagina). */
    @GetMapping
    public ResponseEntity<PageResponseDTO<EditorialResponseDTO>> listar(
            @RequestParam(required = false) String filtro,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(service.listar(filtro, estado, page, size));
    }

    @GetMapping("/{code}")
    public ResponseEntity<EditorialResponseDTO> obtener(@PathVariable Integer code) {
        return ResponseEntity.ok(service.obtener(code));
    }

    // Boton verde "+" -> B-7.1 Adicionar Editoriales
    @PostMapping
    public ResponseEntity<EditorialResponseDTO> crear(@Valid @RequestBody EditorialRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(dto));
    }

    // Icono Modificar (lapiz) -> B-7.2 Modificar Editoriales
    @PutMapping("/{code}")
    public ResponseEntity<EditorialResponseDTO> actualizar(@PathVariable Integer code,
                                                       @Valid @RequestBody EditorialRequestDTO dto) {
        return ResponseEntity.ok(service.actualizar(code, dto));
    }

    // Icono Eliminar (B): baja logica, NO borra la fila
    @DeleteMapping("/{code}")
    public ResponseEntity<Void> anular(@PathVariable Integer code) {
        service.anular(code);
        return ResponseEntity.noContent().build();
    }

    // Icono Habilitar (H)
    @PutMapping("/{code}/habilitar")
    public ResponseEntity<Void> habilitar(@PathVariable Integer code) {
        service.habilitar(code);
        return ResponseEntity.noContent().build();
    }
}
