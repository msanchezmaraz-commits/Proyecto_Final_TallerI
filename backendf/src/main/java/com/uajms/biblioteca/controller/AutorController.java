package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.request.AutorRequestDTO;
import com.uajms.biblioteca.dto.response.AutorResponseDTO;
import com.uajms.biblioteca.dto.response.PageResponseDTO;
import com.uajms.biblioteca.service.IAutorService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * B-9 Gestion Autores del PDF v4. Pueden entrar los roles ADMINISTRADOR y BIBLIOTECARIO
 * (ver SecurityConfig: /api/biblioteca/**).
 */
@RestController
@RequestMapping("/api/biblioteca/autores")
public class AutorController {

    @Autowired
    private IAutorService service;

    /** [1] Filtro (nombre + apellidos, Enter), [2] estado (1 Activos / 0 Bajas / vacio Todos), [3] paginador (15 por pagina). */
    @GetMapping
    public ResponseEntity<PageResponseDTO<AutorResponseDTO>> listar(
            @RequestParam(required = false) String filtro,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size
    ) {
        return ResponseEntity.ok(service.listar(filtro, estado, page, size));
    }

    @GetMapping("/{coda}")
    public ResponseEntity<AutorResponseDTO> obtener(@PathVariable Integer coda) {
        return ResponseEntity.ok(service.obtener(coda));
    }

    // Boton verde "+" -> B-9.1 Adicionar Nuevo Autor
    @PostMapping
    public ResponseEntity<AutorResponseDTO> crear(@Valid @RequestBody AutorRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(dto));
    }

    // Icono Modificar (lapiz) -> B-9.2
    @PutMapping("/{coda}")
    public ResponseEntity<AutorResponseDTO> actualizar(@PathVariable Integer coda,
                                                       @Valid @RequestBody AutorRequestDTO dto) {
        return ResponseEntity.ok(service.actualizar(coda, dto));
    }

    // Icono Eliminar (B) -> B-9.3: baja logica
    @DeleteMapping("/{coda}")
    public ResponseEntity<Void> anular(@PathVariable Integer coda) {
        service.anular(coda);
        return ResponseEntity.noContent().build();
    }

    // Icono Habilitar (H) -> B-9.4
    @PutMapping("/{coda}/habilitar")
    public ResponseEntity<Void> habilitar(@PathVariable Integer coda) {
        service.habilitar(coda);
        return ResponseEntity.noContent().build();
    }
}
