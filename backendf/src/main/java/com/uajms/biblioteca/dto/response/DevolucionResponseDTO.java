package com.uajms.biblioteca.dto.response;

/** Pantalla B-14: una devolucion registrada (estado 1 = Activo, 0 = Anulado). */
public record DevolucionResponseDTO(Integer codd, String fecha, Integer codp, String estudiante, Integer estado) {}
