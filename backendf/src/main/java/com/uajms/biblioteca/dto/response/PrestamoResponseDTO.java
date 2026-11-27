package com.uajms.biblioteca.dto.response;

import java.util.List;

/** Pantallas B-12 / B-13: tipopres 1 = Domicilio, 2 = En sala. "detalle" solo viene al pedir un prestamo puntual. */
public record PrestamoResponseDTO(
        Integer codp, String fecha, String ci, String estudiante, String fini, String ffin,
        Integer tipopres, Integer estado, Integer cantidad, Integer pendientes, String registradoPor,
        List<DetallePrestamoDTO> detalle) {

    public PrestamoResponseDTO withDetalle(List<DetallePrestamoDTO> nuevo) {
        return new PrestamoResponseDTO(codp, fecha, ci, estudiante, fini, ffin, tipopres, estado,
                cantidad, pendientes, registradoPor, nuevo);
    }
}
