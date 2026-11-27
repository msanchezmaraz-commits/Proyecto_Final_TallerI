package com.uajms.biblioteca.service;

import com.uajms.biblioteca.dto.request.EjemplarCreateDTO;
import com.uajms.biblioteca.dto.request.EjemplarUpdateDTO;
import com.uajms.biblioteca.dto.response.EjemplarResponseDTO;
import com.uajms.biblioteca.dto.response.PageResponseDTO;

public interface IEjemplarService {
    PageResponseDTO<EjemplarResponseDTO> listar(Integer codt, Integer estado, int page, int size);
    EjemplarResponseDTO crear(EjemplarCreateDTO dto);
    EjemplarResponseDTO modificarInventario(Integer codinv, EjemplarUpdateDTO dto);
    void anular(Integer codinv);
    void habilitar(Integer codinv);
}
