package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.response.GrupoMenuDTO;
import com.uajms.biblioteca.service.IMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/menus")
public class MenuController {

    @Autowired
    private IMenuService menuService;

    // Ejemplo: GET /api/menus/ADMINISTRADOR
    @GetMapping("/{nombreRol}")
    public ResponseEntity<List<GrupoMenuDTO>> obtenerPorRol(@PathVariable String nombreRol) {
        return ResponseEntity.ok(menuService.obtenerMenuPorRol(nombreRol));
    }
}
