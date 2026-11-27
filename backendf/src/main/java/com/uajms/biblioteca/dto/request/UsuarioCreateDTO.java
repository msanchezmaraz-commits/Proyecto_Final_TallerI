package com.uajms.biblioteca.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Set;

@Data
public class UsuarioCreateDTO {

    @NotBlank
    private String login;

    @NotBlank
    private String password;

    @NotBlank
    private String nombre;

    private String ap;

    private String am;

    @NotBlank
    private String genero; // F o M

    @NotBlank
    private String tipoper; // A o P

    @NotBlank
    private String ci;

    private Set<Integer> idsRoles;
}
