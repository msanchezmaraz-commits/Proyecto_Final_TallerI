package com.uajms.biblioteca.service;

import com.uajms.biblioteca.dto.request.TextoRequestDTO;
import com.uajms.biblioteca.dto.response.PageResponseDTO;
import com.uajms.biblioteca.dto.response.TextoResponseDTO;
import org.springframework.web.multipart.MultipartFile;

public interface ITextoService {
    PageResponseDTO<TextoResponseDTO> listar(String filtro, Integer code, Integer coda, Integer codtipo,
                                             Integer estado, int page, int size);
    TextoResponseDTO obtener(Integer codt);
    TextoResponseDTO crear(TextoRequestDTO dto, MultipartFile archivo);
    TextoResponseDTO actualizar(Integer codt, TextoRequestDTO dto, MultipartFile archivo);
    void anular(Integer codt);
    void habilitar(Integer codt);
}
