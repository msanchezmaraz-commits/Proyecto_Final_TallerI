package com.uajms.biblioteca.service;

import com.uajms.biblioteca.dto.request.TipoRequestDTO;
import com.uajms.biblioteca.dto.response.TipoResponseDTO;
import com.uajms.biblioteca.dto.response.PageResponseDTO;

public interface ITipoService {
    PageResponseDTO<TipoResponseDTO> listar(String filtro, Integer estado, int page, int size);
    TipoResponseDTO obtener(Integer codtipo);
    TipoResponseDTO crear(TipoRequestDTO dto);
    TipoResponseDTO actualizar(Integer codtipo, TipoRequestDTO dto);
    void anular(Integer codtipo);
    void habilitar(Integer codtipo);
}
