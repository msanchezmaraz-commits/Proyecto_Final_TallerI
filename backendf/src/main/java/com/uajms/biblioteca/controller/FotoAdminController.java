package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.response.FotoResponseDTO;
import com.uajms.biblioteca.service.IFotoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * Foto de CUALQUIER persona, desde la pantalla B-4 (Gestion Usuarios).
 * Solo rol ADMINISTRADOR (ver SecurityConfig: /api/admin/**).
 */
@RestController
@RequestMapping("/api/admin/fotos")
public class FotoAdminController {

    @Autowired
    private IFotoService fotoService;

    @PostMapping("/{codper}")
    public ResponseEntity<FotoResponseDTO> subir(@PathVariable Integer codper,
                                                  @RequestParam("archivo") MultipartFile archivo) {
        return ResponseEntity.ok(new FotoResponseDTO(codper, fotoService.guardar(codper, archivo)));
    }

    @DeleteMapping("/{codper}")
    public ResponseEntity<FotoResponseDTO> eliminar(@PathVariable Integer codper) {
        fotoService.eliminar(codper);
        return ResponseEntity.ok(new FotoResponseDTO(codper, null));
    }
}
