package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.response.ComboDTO;
import com.uajms.biblioteca.service.IComboService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Listas desplegables para B-10 (areas, editoriales, tipos, autores) y los filtros de B-10 / B-11. */
@RestController
@RequestMapping("/api/biblioteca/combos")
public class ComboController {

    @Autowired
    private IComboService service;

    @GetMapping("/areas")
    public ResponseEntity<List<ComboDTO>> areas() { return ResponseEntity.ok(service.areas()); }

    @GetMapping("/editoriales")
    public ResponseEntity<List<ComboDTO>> editoriales() { return ResponseEntity.ok(service.editoriales()); }

    @GetMapping("/tipos")
    public ResponseEntity<List<ComboDTO>> tipos() { return ResponseEntity.ok(service.tipos(false)); }

    @GetMapping("/autores")
    public ResponseEntity<List<ComboDTO>> autores() { return ResponseEntity.ok(service.autores()); }
}
