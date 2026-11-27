package com.uajms.biblioteca.dto.response;

import java.util.List;

/** App movil: un prestamo del usuario con sus libros. */
public record MovilPrestamoDTO(Integer codp, String fecha, String fini, String ffin, String tipo,
                               String estado, List<MovilLibroDTO> libros) {}
