package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.request.UsuarioCreateDTO;
import com.uajms.biblioteca.dto.response.UsuarioResponseDTO;
import com.uajms.biblioteca.service.IUsuarioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    @Autowired
    private IUsuarioService usuarioService;

    @GetMapping
    public ResponseEntity<List<UsuarioResponseDTO>> listar() {
        return ResponseEntity.ok(usuarioService.listarTodos());
    }

    @GetMapping("/{login}")
    public ResponseEntity<UsuarioResponseDTO> obtener(@PathVariable String login) {
        return ResponseEntity.ok(usuarioService.obtenerPorLogin(login));
    }

    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> crear(@Valid @RequestBody UsuarioCreateDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.crear(dto));
    }

    @DeleteMapping("/{login}")
    public ResponseEntity<Void> anular(@PathVariable String login) {
        usuarioService.anular(login);
        return ResponseEntity.noContent().build();
    }
}
