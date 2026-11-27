package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.request.AccesoRequestDTO;
import com.uajms.biblioteca.dto.request.PasswordRequestDTO;
import com.uajms.biblioteca.dto.request.PersonaRequestDTO;
import com.uajms.biblioteca.dto.response.PersonaPageResponseDTO;
import com.uajms.biblioteca.dto.response.PersonaResponseDTO;
import com.uajms.biblioteca.service.IPersonaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * CRUD Personal, pantalla B-4 "Gestion Usuarios" del PDF.
 * Solo rol ADMINISTRADOR (ver SecurityConfig: /api/admin/**).
 */
@RestController
@RequestMapping("/api/admin/personas")
public class PersonaController {

    @Autowired
    private IPersonaService personaService;

    /**
     * [2] Filtro (nombre+apellidos), [6] estado (1 Activos / 0 Bajas / vacio Todos),
     * [10] tipoper (A Administrativos / P Publico / vacio Todos), [9] paginador (15 por pagina).
     */
    @GetMapping
    public ResponseEntity<PersonaPageResponseDTO> listar(
            @RequestParam(required = false) String filtro,
            @RequestParam(required = false) Integer estado,
            @RequestParam(required = false) String tipoper,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size
    ) {
        return ResponseEntity.ok(personaService.listar(filtro, estado, tipoper, page, size));
    }

    @GetMapping("/{codper}")
    public ResponseEntity<PersonaResponseDTO> obtener(@PathVariable Integer codper) {
        return ResponseEntity.ok(personaService.obtener(codper));
    }

    // [13] Nuevo Personal -> B-4.1
    @PostMapping
    public ResponseEntity<PersonaResponseDTO> crear(@Valid @RequestBody PersonaRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(personaService.crear(dto));
    }

    // icono Modificar (lapiz) -> B-4.2
    @PutMapping("/{codper}")
    public ResponseEntity<PersonaResponseDTO> actualizar(@PathVariable Integer codper,
                                                         @Valid @RequestBody PersonaRequestDTO dto) {
        return ResponseEntity.ok(personaService.actualizar(codper, dto));
    }

    // icono Eliminar (B) -> B-4.3: baja logica, NO borra la fila
    @DeleteMapping("/{codper}")
    public ResponseEntity<Void> anular(@PathVariable Integer codper) {
        personaService.anular(codper);
        return ResponseEntity.noContent().build();
    }

    // icono Habilitar (H) -> B-4.4
    @PutMapping("/{codper}/habilitar")
    public ResponseEntity<Void> habilitar(@PathVariable Integer codper) {
        personaService.habilitar(codper);
        return ResponseEntity.noContent().build();
    }

    // icono candado cerrado/con X (K) -> B-4.5: crea login+password por primera vez
    @PostMapping("/{codper}/acceso")
    public ResponseEntity<PersonaResponseDTO> asignarAcceso(@PathVariable Integer codper,
                                                             @Valid @RequestBody AccesoRequestDTO dto) {
        return ResponseEntity.ok(personaService.asignarAcceso(codper, dto));
    }

    // icono candado abierto (K) -> B-4.6: solo cambia el password, username bloqueado
    @PutMapping("/{codper}/acceso")
    public ResponseEntity<PersonaResponseDTO> modificarAcceso(@PathVariable Integer codper,
                                                               @Valid @RequestBody PasswordRequestDTO dto) {
        return ResponseEntity.ok(personaService.modificarAcceso(codper, dto));
    }
}
