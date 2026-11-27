package com.uajms.biblioteca.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.util.List;

@Data
public class PersonaRequestDTO {

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    private String ap;

    private String am;

    @NotBlank(message = "El genero es obligatorio")
    @Pattern(regexp = "[FM]", message = "El genero debe ser F o M")
    private String genero;

    @NotBlank(message = "El tipo de persona es obligatorio")
    @Pattern(regexp = "[AP]", message = "El tipo debe ser A (administrativo) o P (publico)")
    private String tipoper;

    @NotBlank(message = "La cedula es obligatoria")
    private String ci;

    // 1 = Activo, 0 = Anulado (si viene vacio se asume 1)
    private Integer estado;

    private String foto;

    // Lista de numeros de telefono (tabla TELEFONOS). Puede venir vacia.
    @Valid
    private List<TelefonoDTO> telefonos;
}
