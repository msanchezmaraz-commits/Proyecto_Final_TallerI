package com.uajms.biblioteca.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Formato de respuesta del login, tal como lo pide el PDF (seccion 7. PANTALLAS,
 * "RESPUESTA SERVIDOR"): fecha, cedula, user (nombre completo), token, username (login).
 * Campos extra: "roles" (menu dinamico B-2), "codper" y "foto" (foto de la persona, B-3).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponseDTO {
    private String fecha;
    private String saludo;
    private String cedula;
    private String user;
    private String token;
    private String username;
    // Codigo de la persona (CODPER). La foto se guarda en el backend con este mismo codigo: 1.webp, 2.png...
    private Integer codper;
    // Nombre del archivo de la foto ("1.webp") o null si la persona no tiene foto (se usa la de por defecto)
    private String foto;
    private List<String> roles;
}
