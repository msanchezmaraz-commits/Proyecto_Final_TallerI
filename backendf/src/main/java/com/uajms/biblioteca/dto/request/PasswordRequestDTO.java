package com.uajms.biblioteca.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** B-4.6 Modificar datos de acceso: solo cambia el password, el username queda bloqueado. */
@Data
public class PasswordRequestDTO {

    @NotBlank(message = "La contrasena es obligatoria")
    private String password;

    @NotBlank(message = "Debes repetir la contrasena")
    private String repetirPassword;
}
