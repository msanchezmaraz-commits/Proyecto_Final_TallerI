package com.uajms.biblioteca.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AutorRequestDTO {

    @NotBlank(message = "El nombre del autor es obligatorio")
    @Size(max = 60, message = "El nombre no puede pasar de 60 caracteres")
    private String nombre;

    @Size(max = 40, message = "El apellido paterno no puede pasar de 40 caracteres")
    private String ap;

    @Size(max = 40, message = "El apellido materno no puede pasar de 40 caracteres")
    private String am;

    // F o M; puede venir vacio (en AUTORES el genero es opcional)
    @Pattern(regexp = "^[FM]?$", message = "El genero debe ser F o M")
    private String genero;

    // 1 = Activo, 0 = Anulado (si viene vacio se asume 1 al crear y no se cambia al modificar)
    private Integer estado;
}
