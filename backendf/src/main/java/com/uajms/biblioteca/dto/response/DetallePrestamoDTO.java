package com.uajms.biblioteca.dto.response;

/** Detalle de un prestamo: estado 1 = Prestado, 0 = Devuelto. */
public record DetallePrestamoDTO(Integer codinv, String titulo, Integer estado) {}
