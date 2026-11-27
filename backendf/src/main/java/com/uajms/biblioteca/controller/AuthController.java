package com.uajms.biblioteca.controller;

import com.uajms.biblioteca.dto.request.LoginRequestDTO;
import com.uajms.biblioteca.dto.response.AuthResponseDTO;
import com.uajms.biblioteca.security.jwt.JwtUtils;
import com.uajms.biblioteca.security.services.UserDetailsImpl;
import com.uajms.biblioteca.service.IFotoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private IFotoService fotoService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getLogin(), loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        // Formato de respuesta tal como pide el PDF:
        // { "fecha", "cedula", "user", "token", "username" } (+ "roles" para el menu)
        
        String saludo = "";   // el saludo ya no se muestra (queda vacio)
        AuthResponseDTO respuesta = new AuthResponseDTO(
                LocalDate.now().toString(),
                saludo,
                userDetails.getCedula(),
                userDetails.getNombreCompleto(),
                jwt,
                userDetails.getUsername(),
                userDetails.getCodper(),
                fotoService.nombreFoto(userDetails.getCodper()),   // archivo real en la carpeta fotos (o null)
                roles
        );

        return ResponseEntity.ok(respuesta);
    }
}
