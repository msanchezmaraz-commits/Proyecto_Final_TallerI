package com.uajms.biblioteca.service;
import com.uajms.biblioteca.dto.response.PageResponseDTO;

import com.uajms.biblioteca.dto.request.RolRequestDTO;
import com.uajms.biblioteca.dto.response.RolResponseDTO;

import java.util.List;

public interface IRolService {
    List<RolResponseDTO> listar();
    RolResponseDTO obtener(Integer codr);
    RolResponseDTO crear(RolRequestDTO dto);
    RolResponseDTO actualizar(Integer codr, RolRequestDTO dto);
    void anular(Integer codr);
    PageResponseDTO<RolResponseDTO> buscar(String filtro, Integer estado, int page, int size);
    void habilitar(Integer codr);
}
