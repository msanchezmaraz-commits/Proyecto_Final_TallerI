package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.response.FotoResponseDTO;
import com.uajms.biblioteca.security.services.UserDetailsImpl;
import com.uajms.biblioteca.service.IFotoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;

/**
 * Fotos de las personas (pantallas B-3 y B-3.2 del PDF).
 *  - GET    /api/fotos/{codper}   -> devuelve la imagen (o la foto por defecto). Es publico para
 *                                    que un <img src="..."> del navegador pueda cargarla.
 *  - POST   /api/fotos/mi-foto    -> el usuario conectado cambia SU foto (B-3.2).
 *  - DELETE /api/fotos/mi-foto    -> el usuario conectado elimina SU foto.
 */
@RestController
@RequestMapping("/api/fotos")
public class FotoController {

    @Autowired
    private IFotoService fotoService;

    @GetMapping("/{codper}")
    public ResponseEntity<Resource> ver(@PathVariable Integer codper) {
        Path ruta = fotoService.rutaFoto(codper);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(fotoService.tipoContenido(ruta)))
                .cacheControl(CacheControl.noCache())
                .body(new FileSystemResource(ruta));
    }

    @PostMapping("/mi-foto")
    public ResponseEntity<FotoResponseDTO> subirMiFoto(@RequestParam("archivo") MultipartFile archivo,
                                                        @AuthenticationPrincipal UserDetailsImpl usuario) {
        String nombre = fotoService.guardar(usuario.getCodper(), archivo);
        return ResponseEntity.ok(new FotoResponseDTO(usuario.getCodper(), nombre));
    }

    @DeleteMapping("/mi-foto")
    public ResponseEntity<FotoResponseDTO> eliminarMiFoto(@AuthenticationPrincipal UserDetailsImpl usuario) {
        fotoService.eliminar(usuario.getCodper());
        return ResponseEntity.ok(new FotoResponseDTO(usuario.getCodper(), null));
    }
}
