package com.uajms.biblioteca.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/** B-13: prestamo y ejemplares (CODINV) que se estan devolviendo. */
public record DevolucionRequestDTO(
        @NotNull(message = "Seleccione un prestamo") Integer codp,
        @NotEmpty(message = "Marque al menos un ejemplar a devolver") List<Integer> codinvs) {}
