package com.uajms.biblioteca.service.impl;

import com.uajms.biblioteca.dto.request.AutorRequestDTO;
import com.uajms.biblioteca.dto.response.AutorResponseDTO;
import com.uajms.biblioteca.dto.response.PageResponseDTO;
import com.uajms.biblioteca.exception.ResourceNotFoundException;
import com.uajms.biblioteca.model.AutorE;
import com.uajms.biblioteca.repository.AutorRepo;
import com.uajms.biblioteca.service.IAutorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/** Gestion de Autores (B-9): tabla AUTORES. */
@Service
public class AutorServiceImpl implements IAutorService {

    @Autowired
    private AutorRepo repo;

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<AutorResponseDTO> listar(String filtro, Integer estado, int page, int size) {
        // Nunca se envian null a la consulta (ver comentario en AutorRepo.buscar)
        String filtroLimpio = (filtro != null) ? filtro.trim() : "";
        int estadoFiltro = (estado != null) ? estado : -1;
        int tamano = Math.min(Math.max(size, 1), 100);

        Page<AutorE> resultado = repo.buscar(
                filtroLimpio, estadoFiltro,
                PageRequest.of(Math.max(page, 0), tamano, Sort.by("ap", "am", "nombre", "coda"))
        );

        List<AutorResponseDTO> content = resultado.getContent().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());

        return new PageResponseDTO<>(
                content,
                resultado.getNumber(),
                resultado.getSize(),
                resultado.getTotalElements(),
                resultado.getTotalPages()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public AutorResponseDTO obtener(Integer coda) {
        return toDTO(buscar(coda));
    }

    @Override
    @Transactional
    public AutorResponseDTO crear(AutorRequestDTO dto) {
        AutorE autor = new AutorE();
        aplicarDatos(autor, dto);
        autor.setEstado(dto.getEstado() != null ? dto.getEstado() : 1);
        return toDTO(repo.save(autor));
    }

    @Override
    @Transactional
    public AutorResponseDTO actualizar(Integer coda, AutorRequestDTO dto) {
        AutorE autor = buscar(coda);
        aplicarDatos(autor, dto);
        if (dto.getEstado() != null) {
            autor.setEstado(dto.getEstado());
        }
        return toDTO(repo.save(autor));
    }

    // B-9.3: baja logica, NO borra la fila
    @Override
    @Transactional
    public void anular(Integer coda) {
        AutorE autor = buscar(coda);
        autor.setEstado(0);
        repo.save(autor);
    }

    // B-9.4: habilitar un autor dado de baja
    @Override
    @Transactional
    public void habilitar(Integer coda) {
        AutorE autor = buscar(coda);
        autor.setEstado(1);
        repo.save(autor);
    }

    private AutorE buscar(Integer coda) {
        return repo.findById(coda)
                .orElseThrow(() -> new ResourceNotFoundException("Autor no encontrado: " + coda));
    }

    private void aplicarDatos(AutorE autor, AutorRequestDTO dto) {
        autor.setNombre(dto.getNombre().trim());
        autor.setAp(vacioANulo(dto.getAp()));
        autor.setAm(vacioANulo(dto.getAm()));
        autor.setGenero(vacioANulo(dto.getGenero()));
    }

    private String vacioANulo(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }

    private AutorResponseDTO toDTO(AutorE a) {
        return new AutorResponseDTO(
                a.getCoda(), a.getNombre(), a.getAp(), a.getAm(),
                a.getGenero(), a.getEstado(), a.getNombreCompleto());
    }
}
