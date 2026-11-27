package com.uajms.biblioteca.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AutorResponseDTO {
    private Integer coda;
    private String nombre;
    private String ap;
    private String am;
    private String genero;
    private Integer estado;
    private String nombreCompleto;
}
