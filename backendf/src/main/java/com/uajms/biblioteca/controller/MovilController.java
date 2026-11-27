package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.response.MovilPrestamoDTO;
import com.uajms.biblioteca.service.IMovilService;
import com.uajms.biblioteca.util.SesionUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Aplicacion movil: el login usa la API "POST /api/auth/login" y despues esta API lista los
 * prestamos del usuario conectado (el token JWT va en el header Authorization: Bearer ...).
 */
@RestController
@RequestMapping("/api/movil")
public class MovilController {

    @Autowired
    private IMovilService service;

    @GetMapping("/prestamos")
    public ResponseEntity<List<MovilPrestamoDTO>> misPrestamos() {
        return ResponseEntity.ok(service.misPrestamos(SesionUtil.loginActual()));
    }
}
