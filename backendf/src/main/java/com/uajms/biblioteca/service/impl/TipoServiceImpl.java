package com.uajms.biblioteca.service.impl;

import com.uajms.biblioteca.dto.request.TipoRequestDTO;
import com.uajms.biblioteca.dto.response.TipoResponseDTO;
import com.uajms.biblioteca.dto.response.PageResponseDTO;
import com.uajms.biblioteca.exception.ResourceNotFoundException;
import com.uajms.biblioteca.model.TipoE;
import com.uajms.biblioteca.repository.TipoRepo;
import com.uajms.biblioteca.service.ITipoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/** Gestion de Tipos de texto (B-8 Gestion de Tipos): tabla TIPOS. */
@Service
public class TipoServiceImpl implements ITipoService {

    @Autowired
    private TipoRepo repo;

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<TipoResponseDTO> listar(String filtro, Integer estado, int page, int size) {
        // Nunca se envian null a la consulta (ver comentario en TipoRepo.buscar)
        String filtroLimpio = (filtro != null) ? filtro.trim() : "";
        int estadoFiltro = (estado != null) ? estado : -1;
        int tamano = Math.min(Math.max(size, 1), 100);

        Page<TipoE> resultado = repo.buscar(
                filtroLimpio, estadoFiltro,
                PageRequest.of(Math.max(page, 0), tamano, Sort.by("nombre", "codtipo"))
        );

        List<TipoResponseDTO> content = resultado.getContent().stream()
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
    public TipoResponseDTO obtener(Integer codtipo) {
        return toDTO(buscar(codtipo));
    }

    @Override
    @Transactional
    public TipoResponseDTO crear(TipoRequestDTO dto) {
        String nombre = dto.getNombre().trim();
        validarNombreUnico(nombre, null);

        TipoE x = new TipoE();
        x.setNombre(nombre);
        x.setEstado(dto.getEstado() != null ? dto.getEstado() : 1);
        x.setSw(dto.getSw() != null ? dto.getSw() : 0);
        return toDTO(repo.save(x));
    }

    @Override
    @Transactional
    public TipoResponseDTO actualizar(Integer codtipo, TipoRequestDTO dto) {
        TipoE x = buscar(codtipo);
        String nombre = dto.getNombre().trim();
        validarNombreUnico(nombre, codtipo);

        x.setNombre(nombre);
        if (dto.getEstado() != null) {
            x.setEstado(dto.getEstado());
        }
        if (dto.getSw() != null) {
            x.setSw(dto.getSw());
        }
        return toDTO(repo.save(x));
    }

    // Baja logica (icono B): NO borra la fila
    @Override
    @Transactional
    public void anular(Integer codtipo) {
        TipoE x = buscar(codtipo);
        x.setEstado(0);
        repo.save(x);
    }

    // Habilitar (icono H): vuelve a dejar activo lo que estaba de baja
    @Override
    @Transactional
    public void habilitar(Integer codtipo) {
        TipoE x = buscar(codtipo);
        x.setEstado(1);
        repo.save(x);
    }

    private TipoE buscar(Integer codtipo) {
        return repo.findById(codtipo)
                .orElseThrow(() -> new ResourceNotFoundException("Tipo no encontrado: " + codtipo));
    }

    // El nombre no se puede repetir (sin importar mayusculas/minusculas)
    private void validarNombreUnico(String nombre, Integer codActual) {
        repo.findFirstByNombreIgnoreCase(nombre).ifPresent(otro -> {
            if (codActual == null || !otro.getCodtipo().equals(codActual)) {
                String extra = (otro.getEstado() != null && otro.getEstado() == 0)
                        ? " (esta dado de baja, puede habilitarlo)"
                        : "";
                throw new IllegalArgumentException("Ya existe un tipo con ese nombre: " + nombre + extra);
            }
        });
    }

    private TipoResponseDTO toDTO(TipoE x) {
        return new TipoResponseDTO(x.getCodtipo(), x.getNombre(), x.getEstado(), x.getSw());
    }
}
