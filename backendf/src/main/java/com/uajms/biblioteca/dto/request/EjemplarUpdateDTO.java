package com.uajms.biblioteca.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record EjemplarUpdateDTO(
        @NotNull(message = "Ingrese el nuevo numero de inventario")
        @Min(value = 1, message = "El numero de inventario debe ser mayor a 0") Integer nuevoCodinv) {}
