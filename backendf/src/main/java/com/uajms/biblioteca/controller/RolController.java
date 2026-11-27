package com.uajms.biblioteca.controller;
import com.uajms.biblioteca.dto.response.PageResponseDTO;

import com.uajms.biblioteca.dto.request.RolRequestDTO;
import com.uajms.biblioteca.dto.response.RolResponseDTO;
import com.uajms.biblioteca.service.IRolService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** CRUD Roles (proceso "Roles" del menu Sistema). Solo rol ADMINISTRADOR. */
@RestController
@RequestMapping("/api/admin/roles")
public class RolController {

    @Autowired
    private IRolService rolService;

    @GetMapping
    public ResponseEntity<List<RolResponseDTO>> listar() {
        return ResponseEntity.ok(rolService.listar());
    }

    @GetMapping("/{codr}")
    public ResponseEntity<RolResponseDTO> obtener(@PathVariable Integer codr) {
        return ResponseEntity.ok(rolService.obtener(codr));
    }

    @PostMapping
    public ResponseEntity<RolResponseDTO> crear(@Valid @RequestBody RolRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(rolService.crear(dto));
    }

    @PutMapping("/{codr}")
    public ResponseEntity<RolResponseDTO> actualizar(@PathVariable Integer codr,
                                                     @Valid @RequestBody RolRequestDTO dto) {
        return ResponseEntity.ok(rolService.actualizar(codr, dto));
    }

    @DeleteMapping("/{codr}")
    public ResponseEntity<Void> anular(@PathVariable Integer codr) {
        rolService.anular(codr);
        return ResponseEntity.noContent().build();
    }

    // B-15: filtro (Enter), estado (1 Activos / 0 Bajas / vacio Todos), paginador de 15
    @GetMapping("/buscar")
    public ResponseEntity<PageResponseDTO<RolResponseDTO>> buscar(
            @RequestParam(required = false) String filtro,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size) {
        return ResponseEntity.ok(rolService.buscar(filtro, estado, page, size));
    }

    // B-15.4 Habilitar
    @PutMapping("/{codr}/habilitar")
    public ResponseEntity<Void> habilitar(@PathVariable Integer codr) {
        rolService.habilitar(codr);
        return ResponseEntity.noContent().build();
    }

}
