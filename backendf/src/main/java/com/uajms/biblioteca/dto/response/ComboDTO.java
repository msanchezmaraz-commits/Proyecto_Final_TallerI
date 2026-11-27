package com.uajms.biblioteca.dto.response;

/** Elemento de una lista desplegable (area, editorial, tipo, autor). "sw" solo se usa en TIPOS. */
public record ComboDTO(Integer id, String nombre, Integer sw) {}
