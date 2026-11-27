package com.uajms.biblioteca.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProcesoResponseDTO {
    private Integer codp;
    private String nombre;
    private String enlace;
    private Integer estado;
}
