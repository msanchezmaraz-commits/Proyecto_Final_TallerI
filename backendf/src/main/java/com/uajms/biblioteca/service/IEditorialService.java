package com.uajms.biblioteca.service;

import com.uajms.biblioteca.dto.request.EditorialRequestDTO;
import com.uajms.biblioteca.dto.response.EditorialResponseDTO;
import com.uajms.biblioteca.dto.response.PageResponseDTO;

public interface IEditorialService {
    PageResponseDTO<EditorialResponseDTO> listar(String filtro, Integer estado, int page, int size);
    EditorialResponseDTO obtener(Integer code);
    EditorialResponseDTO crear(EditorialRequestDTO dto);
    EditorialResponseDTO actualizar(Integer code, EditorialRequestDTO dto);
    void anular(Integer code);
    void habilitar(Integer code);
}
