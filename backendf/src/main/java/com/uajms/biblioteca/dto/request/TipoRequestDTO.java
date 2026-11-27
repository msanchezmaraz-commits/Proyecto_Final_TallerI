package com.uajms.biblioteca.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class TipoRequestDTO {

    @NotBlank(message = "El nombre del tipo es obligatorio")
    @Size(max = 40, message = "El nombre no puede pasar de 40 caracteres")
    private String nombre;

    // 1 = Activo, 0 = Anulado (si viene vacio se asume 1 al crear y no se cambia al modificar)
    private Integer estado;

    // "Con Documento": 1 = requiere subir el libro digital, 0 = por defecto (si viene vacio se asume 0)
    @Min(value = 0, message = "SW debe ser 0 o 1")
    @Max(value = 1, message = "SW debe ser 0 o 1")
    private Integer sw;
}
