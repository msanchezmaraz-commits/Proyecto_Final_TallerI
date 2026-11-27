package com.uajms.biblioteca.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RolResponseDTO {
    private Integer codr;
    private String nombre;
    private Integer estado;
    private List<MenuResumenDTO> menus;
}
