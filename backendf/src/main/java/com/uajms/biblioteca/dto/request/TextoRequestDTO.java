package com.uajms.biblioteca.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/** Datos del formulario B-10.1 / B-10.2 (el documento digital viaja aparte, como archivo). */
public record TextoRequestDTO(
        @NotBlank(message = "El titulo es obligatorio")
        @Size(max = 150, message = "El titulo no puede pasar de 150 caracteres") String titulo,
        @Size(max = 1000, message = "El resumen no puede pasar de 1000 caracteres") String resumen,
        @Size(max = 20, message = "El ISBN no puede pasar de 20 caracteres") String isbn,
        Integer edicion,
        String fechapub,                       // aaaa-mm-dd (opcional)
        @NotNull(message = "Seleccione un area") Integer coda,
        @NotNull(message = "Seleccione una editorial") Integer code,
        @NotNull(message = "Seleccione un tipo") Integer codtipo,
        List<Integer> idsAutores) {}
