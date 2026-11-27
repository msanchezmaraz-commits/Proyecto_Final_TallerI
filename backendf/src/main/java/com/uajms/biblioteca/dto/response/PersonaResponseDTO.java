package com.uajms.biblioteca.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PersonaResponseDTO {
    private Integer codper;
    private String nombre;
    private String ap;
    private String am;
    private String genero;
    private Integer estado;
    private String tipoper;
    private String foto;
    private String ci;
    private String nombreCompleto;
    private List<String> telefonos;
    // true si la persona ya tiene login/password (tabla USUARIOS) -> icono candado abierto/cerrado (B-4, columna K)
    private Boolean tieneAcceso;
    private String loginAsignado;
}
