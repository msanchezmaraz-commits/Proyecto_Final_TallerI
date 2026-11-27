package com.uajms.biblioteca.service;

import com.uajms.biblioteca.dto.request.DevolucionRequestDTO;
import com.uajms.biblioteca.dto.response.DetalleDevolucionDTO;
import com.uajms.biblioteca.dto.response.DevolucionResponseDTO;
import com.uajms.biblioteca.dto.response.PageResponseDTO;
import com.uajms.biblioteca.dto.response.PrestamoResponseDTO;

import java.util.List;

public interface IDevolucionService {
    /** B-13: prestamos activos. situacion "P" = con ejemplares por devolver, "D" = ya devueltos por completo. */
    PageResponseDTO<PrestamoResponseDTO> listarPrestamos(String fechaIni, String fechaFin, String estudiante,
                                                         String nro, String situacion, int page, int size);
    Integer registrar(DevolucionRequestDTO dto);

    /** B-14: devoluciones registradas. */
    PageResponseDTO<DevolucionResponseDTO> listarDevoluciones(String fechaIni, String fechaFin, String estudiante,
                                                              Integer estado, int page, int size);
    List<DetalleDevolucionDTO> detalle(Integer codd);
    void anular(Integer codd);
}
