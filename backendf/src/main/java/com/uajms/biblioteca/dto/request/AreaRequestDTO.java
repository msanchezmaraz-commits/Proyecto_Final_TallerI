package com.uajms.biblioteca.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class AreaRequestDTO {

    @NotBlank(message = "El nombre del area es obligatorio")
    @Size(max = 40, message = "El nombre no puede pasar de 40 caracteres")
    private String nombre;

    // 1 = Activo, 0 = Anulado (si viene vacio se asume 1 al crear y no se cambia al modificar)
    private Integer estado;
    
    @Min(value = 1, message = "El nivel debe ser mayor o igual a 1")
    private Integer nivel;
}
