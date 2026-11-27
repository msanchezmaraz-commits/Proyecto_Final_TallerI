package com.uajms.biblioteca.dto.response;

/** Pantalla B-20: ejemplar digital encontrado. */
public record PublicoTextoDTO(Integer codt, String titulo, String autores, String editorial,
                              String fecha, String area, String tipo) {}
