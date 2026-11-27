package com.uajms.biblioteca.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** B-4.5 Asignar datos de acceso: crea login+password para una persona que aun no tiene. */
@Data
public class AccesoRequestDTO {

    @NotBlank(message = "El nombre de usuario es obligatorio")
    private String login;

    @NotBlank(message = "La contrasena es obligatoria")
    private String password;

    @NotBlank(message = "Debes repetir la contrasena")
    private String repetirPassword;
}
