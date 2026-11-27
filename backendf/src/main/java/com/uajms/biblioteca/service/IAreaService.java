package com.uajms.biblioteca.service;

import com.uajms.biblioteca.dto.request.AreaRequestDTO;
import com.uajms.biblioteca.dto.response.AreaResponseDTO;
import com.uajms.biblioteca.dto.response.PageResponseDTO;

public interface IAreaService {
    PageResponseDTO<AreaResponseDTO> listar(String filtro, Integer estado, int page, int size);
    AreaResponseDTO obtener(Integer coda);
    AreaResponseDTO crear(AreaRequestDTO dto);
    AreaResponseDTO actualizar(Integer coda, AreaRequestDTO dto);
    void anular(Integer coda);
    void habilitar(Integer coda);
}
