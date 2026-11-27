package com.uajms.biblioteca.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Set;

@Data
public class MenuRequestDTO {

    @NotBlank(message = "El nombre del menu es obligatorio")
    private String nombre;

    private Integer estado;

    // Codigos de los procesos (tabla MEPRO) que contiene este menu
    private Set<Integer> idsProcesos;
}
