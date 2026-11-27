package com.uajms.biblioteca.dto.response;

import java.util.List;

/** Pantalla B-10: un texto con su area, editorial, tipo, documento digital y autores. */
public record TextoResponseDTO(
        Integer codt, String titulo, String resumen, String isbn, Integer edicion, String fechapub,
        Integer estado, Integer coda, String area, Integer code, String editorial,
        Integer codtipo, String tipo, Integer sw, String documento, List<AutorMiniDTO> autores) {

    public TextoResponseDTO withAutores(List<AutorMiniDTO> nuevos) {
        return new TextoResponseDTO(codt, titulo, resumen, isbn, edicion, fechapub, estado, coda, area,
                code, editorial, codtipo, tipo, sw, documento, nuevos);
    }
}
