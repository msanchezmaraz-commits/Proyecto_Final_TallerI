package com.uajms.biblioteca.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequestDTO {

    @NotBlank(message = "El usuario es obligatorio")
    private String login;

    @NotBlank(message = "La contrasena es obligatoria")
    private String password;
}
