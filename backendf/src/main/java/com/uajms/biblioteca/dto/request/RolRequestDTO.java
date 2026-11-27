package com.uajms.biblioteca.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Set;

@Data
public class RolRequestDTO {

    @NotBlank(message = "El nombre del rol es obligatorio")
    private String nombre;

    private Integer estado;

    // Codigos de los menus (tabla ROLME) que podra ver este rol
    private Set<Integer> idsMenus;
}
