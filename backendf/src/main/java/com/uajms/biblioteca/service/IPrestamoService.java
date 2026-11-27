package com.uajms.biblioteca.service;

import com.uajms.biblioteca.dto.request.PrestamoRequestDTO;
import com.uajms.biblioteca.dto.response.*;

import java.util.List;

public interface IPrestamoService {
    PageResponseDTO<PrestamoResponseDTO> listar(String fechaIni, String fechaFin, String estudiante,
                                                Integer estado, int page, int size);
    PrestamoResponseDTO obtener(Integer codp);
    List<DetallePrestamoDTO> detalle(Integer codp);
    PrestamoResponseDTO crear(PrestamoRequestDTO dto);
    void anular(Integer codp);
    List<EstudianteDTO> estudiantes(String filtro);
    List<LibreDTO> ejemplaresLibres(String filtro);
}
