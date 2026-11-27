package com.uajms.biblioteca.service;

import com.uajms.biblioteca.dto.request.AutorRequestDTO;
import com.uajms.biblioteca.dto.response.AutorResponseDTO;
import com.uajms.biblioteca.dto.response.PageResponseDTO;

public interface IAutorService {
    PageResponseDTO<AutorResponseDTO> listar(String filtro, Integer estado, int page, int size);
    AutorResponseDTO obtener(Integer coda);
    AutorResponseDTO crear(AutorRequestDTO dto);
    AutorResponseDTO actualizar(Integer coda, AutorRequestDTO dto);
    void anular(Integer coda);
    void habilitar(Integer coda);
}
