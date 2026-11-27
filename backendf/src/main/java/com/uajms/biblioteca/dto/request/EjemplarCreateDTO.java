package com.uajms.biblioteca.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record EjemplarCreateDTO(
        @NotNull(message = "Seleccione un texto") Integer codt,
        @NotNull(message = "Ingrese el numero de inventario")
        @Min(value = 1, message = "El numero de inventario debe ser mayor a 0") Integer codinv) {}
