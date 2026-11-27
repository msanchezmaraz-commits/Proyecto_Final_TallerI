package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.request.AreaRequestDTO;
import com.uajms.biblioteca.dto.response.AreaResponseDTO;
import com.uajms.biblioteca.dto.response.PageResponseDTO;
import com.uajms.biblioteca.service.IAreaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * B-6 Gestion Areas del PDF v4. Pueden entrar los roles ADMINISTRADOR y BIBLIOTECARIO
 * (ver SecurityConfig: /api/biblioteca/**).
 */
@RestController
@RequestMapping("/api/biblioteca/areas")
public class AreaController {

    @Autowired
    private IAreaService service;

    /** [1] Filtro por nombre (Enter), [2] estado (1 Activos / 0 Bajas / vacio Todos), [3] paginador (10 por pagina). */
    @GetMapping
    public ResponseEntity<PageResponseDTO<AreaResponseDTO>> listar(
            @RequestParam(required = false) String filtro,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(service.listar(filtro, estado, page, size));
    }

    @GetMapping("/{coda}")
    public ResponseEntity<AreaResponseDTO> obtener(@PathVariable Integer coda) {
        return ResponseEntity.ok(service.obtener(coda));
    }

    // Boton verde "+" -> B-6.1 Adicionar Areas
    @PostMapping
    public ResponseEntity<AreaResponseDTO> crear(@Valid @RequestBody AreaRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(dto));
    }

    // Icono Modificar (lapiz) -> B-6.2 Modificar Areas
    @PutMapping("/{coda}")
    public ResponseEntity<AreaResponseDTO> actualizar(@PathVariable Integer coda,
                                                       @Valid @RequestBody AreaRequestDTO dto) {
        return ResponseEntity.ok(service.actualizar(coda, dto));
    }

    // Icono Eliminar (B): baja logica, NO borra la fila
    @DeleteMapping("/{coda}")
    public ResponseEntity<Void> anular(@PathVariable Integer coda) {
        service.anular(coda);
        return ResponseEntity.noContent().build();
    }

    // Icono Habilitar (H)
    @PutMapping("/{coda}/habilitar")
    public ResponseEntity<Void> habilitar(@PathVariable Integer coda) {
        service.habilitar(coda);
        return ResponseEntity.noContent().build();
    }
}
