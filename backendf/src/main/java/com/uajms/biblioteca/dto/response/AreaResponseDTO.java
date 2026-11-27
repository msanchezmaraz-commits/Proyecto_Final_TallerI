package com.uajms.biblioteca.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AreaResponseDTO {
    private Integer coda;
    private String nombre;
    private Integer estado;
    private Integer nivel;
}
