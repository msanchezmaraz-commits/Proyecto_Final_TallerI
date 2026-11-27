package com.uajms.biblioteca.service;

import com.uajms.biblioteca.dto.request.AccesoRequestDTO;
import com.uajms.biblioteca.dto.request.PasswordRequestDTO;
import com.uajms.biblioteca.dto.request.PersonaRequestDTO;
import com.uajms.biblioteca.dto.response.PersonaPageResponseDTO;
import com.uajms.biblioteca.dto.response.PersonaResponseDTO;

public interface IPersonaService {

    // filtro/estado/tipoper pueden venir null (sin ese filtro). page empieza en 0.
    PersonaPageResponseDTO listar(String filtro, Integer estado, String tipoper, int page, int size);

    PersonaResponseDTO obtener(Integer codper);

    PersonaResponseDTO crear(PersonaRequestDTO dto);

    PersonaResponseDTO actualizar(Integer codper, PersonaRequestDTO dto);

    void anular(Integer codper);       // B-4.3: baja logica (estado = 0)

    void habilitar(Integer codper);    // B-4.4: reactivar (estado = 1)

    PersonaResponseDTO asignarAcceso(Integer codper, AccesoRequestDTO dto);    // B-4.5

    PersonaResponseDTO modificarAcceso(Integer codper, PasswordRequestDTO dto); // B-4.6
}
