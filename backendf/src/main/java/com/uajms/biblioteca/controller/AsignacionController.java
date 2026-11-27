package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.response.AsignacionItemDTO;
import com.uajms.biblioteca.dto.response.AsignacionPrincipalDTO;
import com.uajms.biblioteca.dto.response.PageResponseDTO;
import com.uajms.biblioteca.service.IAsignacionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * B-17 Asignar procesos a un menu    (tipo = menu-procesos)
 * B-18 Asignar menus a un rol        (tipo = rol-menus)
 * B-19 Asignar roles a un usuario    (tipo = usuario-roles)
 * Solo rol ADMINISTRADOR (/api/admin/**).
 */
@RestController
@RequestMapping("/api/admin/asignaciones/{tipo}")
public class AsignacionController {

    @Autowired
    private IAsignacionService service;

    /** Lista de la izquierda (radio): filtro por nombre, paginador de 10. */
    @GetMapping("/principales")
    public ResponseEntity<PageResponseDTO<AsignacionPrincipalDTO>> principales(
            @PathVariable String tipo,
            @RequestParam(required = false) String filtro,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(service.principales(tipo, filtro, page, size));
    }

    /** Lista de la derecha (checks): modo SI / NO / TODOS. */
    @GetMapping("/{id}/items")
    public ResponseEntity<PageResponseDTO<AsignacionItemDTO>> items(
            @PathVariable String tipo,
            @PathVariable String id,
            @RequestParam(required = false) String filtro,
            @RequestParam(defaultValue = "TODOS") String modo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(service.items(tipo, id, filtro, modo, page, size));
    }

    /** Marcar (asignado=true) o desmarcar (asignado=false) un elemento: se guarda al instante. */
    @PutMapping("/{id}/items/{itemId}")
    public ResponseEntity<Void> asignar(@PathVariable String tipo, @PathVariable String id,
                                        @PathVariable String itemId, @RequestParam boolean asignado) {
        service.asignar(tipo, id, itemId, asignado);
        return ResponseEntity.noContent().build();
    }
}
