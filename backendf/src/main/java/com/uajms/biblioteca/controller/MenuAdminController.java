package com.uajms.biblioteca.controller;
import com.uajms.biblioteca.dto.response.PageResponseDTO;

import com.uajms.biblioteca.dto.request.MenuRequestDTO;
import com.uajms.biblioteca.dto.response.MenuAdminResponseDTO;
import com.uajms.biblioteca.dto.response.ProcesoResponseDTO;
import com.uajms.biblioteca.service.IMenuAdminService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * CRUD Menus (proceso "Menus" del menu Sistema). Solo rol ADMINISTRADOR.
 * Se separa de MenuController (/api/menus/{rol}), que es el que arma el sidebar.
 */
@RestController
@RequestMapping("/api/admin")
public class MenuAdminController {

    @Autowired
    private IMenuAdminService menuAdminService;

    @GetMapping("/menus")
    public ResponseEntity<List<MenuAdminResponseDTO>> listar() {
        return ResponseEntity.ok(menuAdminService.listar());
    }

    @GetMapping("/menus/{codm}")
    public ResponseEntity<MenuAdminResponseDTO> obtener(@PathVariable Integer codm) {
        return ResponseEntity.ok(menuAdminService.obtener(codm));
    }

    @PostMapping("/menus")
    public ResponseEntity<MenuAdminResponseDTO> crear(@Valid @RequestBody MenuRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(menuAdminService.crear(dto));
    }

    @PutMapping("/menus/{codm}")
    public ResponseEntity<MenuAdminResponseDTO> actualizar(@PathVariable Integer codm,
                                                           @Valid @RequestBody MenuRequestDTO dto) {
        return ResponseEntity.ok(menuAdminService.actualizar(codm, dto));
    }

    @DeleteMapping("/menus/{codm}")
    public ResponseEntity<Void> anular(@PathVariable Integer codm) {
        menuAdminService.anular(codm);
        return ResponseEntity.noContent().build();
    }

    // PROCESOS es una tabla estatica: solo se consulta (para elegir que procesos lleva cada menu)
    @GetMapping("/procesos")
    public ResponseEntity<List<ProcesoResponseDTO>> listarProcesos() {
        return ResponseEntity.ok(menuAdminService.listarProcesos());
    }

    // B-16: filtro (Enter), estado (1 Activos / 0 Bajas / vacio Todos), paginador de 10
    @GetMapping("/menus/buscar")
    public ResponseEntity<PageResponseDTO<MenuAdminResponseDTO>> buscar(
            @RequestParam(required = false) String filtro,
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(menuAdminService.buscar(filtro, estado, page, size));
    }

    // B-16.4 Habilitar
    @PutMapping("/menus/{codm}/habilitar")
    public ResponseEntity<Void> habilitar(@PathVariable Integer codm) {
        menuAdminService.habilitar(codm);
        return ResponseEntity.noContent().build();
    }

}
