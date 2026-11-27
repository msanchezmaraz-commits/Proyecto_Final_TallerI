package com.uajms.biblioteca.service;

import com.uajms.biblioteca.dto.response.GrupoMenuDTO;

import java.util.List;

public interface IMenuService {
    List<GrupoMenuDTO> obtenerMenuPorRol(String nombreRol);
}
