package com.uajms.biblioteca.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/** B-12.1: fechas como aaaa-mm-dd, tipopres 1 = Domicilio / 2 = En sala, ci del estudiante y ejemplares a prestar. */
public record PrestamoRequestDTO(
        @NotBlank(message = "Ingrese la fecha") String fecha,
        @NotBlank(message = "Ingrese la fecha de inicio") String fini,
        @NotBlank(message = "Ingrese la fecha fin") String ffin,
        @NotNull(message = "Seleccione el tipo de prestamo") Integer tipopres,
        @NotBlank(message = "Seleccione el estudiante") String ci,
        @NotEmpty(message = "Agregue al menos un ejemplar") List<Integer> codinvs) {}
