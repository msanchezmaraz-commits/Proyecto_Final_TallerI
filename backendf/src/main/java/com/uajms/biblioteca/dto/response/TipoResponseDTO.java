package com.uajms.biblioteca.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TipoResponseDTO {
    private Integer codtipo;
    private String nombre;
    private Integer estado;
    private Integer sw;
}
