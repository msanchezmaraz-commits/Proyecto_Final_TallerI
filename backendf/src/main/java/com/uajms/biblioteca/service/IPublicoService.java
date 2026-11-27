package com.uajms.biblioteca.service;

import com.uajms.biblioteca.dto.response.PageResponseDTO;
import com.uajms.biblioteca.dto.response.PublicoFiltrosDTO;
import com.uajms.biblioteca.dto.response.PublicoTextoDTO;

import java.nio.file.Path;

public interface IPublicoService {
    PublicoFiltrosDTO filtros();
    PageResponseDTO<PublicoTextoDTO> buscar(String titulo, String autor, Integer coda, Integer code, Integer codtipo,
                                            int page, int size);
    PublicoTextoDTO obtener(Integer codt);
    /** Ruta fisica del documento digital del texto. */
    Path documento(Integer codt);
}
