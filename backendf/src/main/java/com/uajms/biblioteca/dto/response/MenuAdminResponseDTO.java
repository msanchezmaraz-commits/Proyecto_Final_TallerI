package com.uajms.biblioteca.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MenuAdminResponseDTO {
    private Integer codm;
    private String nombre;
    private Integer estado;
    private List<ProcesoResponseDTO> procesos;
}
