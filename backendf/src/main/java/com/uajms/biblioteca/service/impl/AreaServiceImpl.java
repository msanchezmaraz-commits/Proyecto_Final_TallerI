package com.uajms.biblioteca.service.impl;

import com.uajms.biblioteca.dto.request.AreaRequestDTO;
import com.uajms.biblioteca.dto.response.AreaResponseDTO;
import com.uajms.biblioteca.dto.response.PageResponseDTO;
import com.uajms.biblioteca.exception.ResourceNotFoundException;
import com.uajms.biblioteca.model.AreaE;
import com.uajms.biblioteca.repository.AreaRepo;
import com.uajms.biblioteca.service.IAreaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/** Gestion de Areas (B-6 Gestion Areas): tabla AREAS. */
@Service
public class AreaServiceImpl implements IAreaService {

    @Autowired
    private AreaRepo repo;

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<AreaResponseDTO> listar(String filtro, Integer estado, int page, int size) {
        // Nunca se envian null a la consulta (ver comentario en AreaRepo.buscar)
        String filtroLimpio = (filtro != null) ? filtro.trim() : "";
        int estadoFiltro = (estado != null) ? estado : -1;
        int tamano = Math.min(Math.max(size, 1), 100);

        Page<AreaE> resultado = repo.buscar(
                filtroLimpio, estadoFiltro,
                PageRequest.of(Math.max(page, 0), tamano, Sort.by("nombre", "coda"))
        );

        List<AreaResponseDTO> content = resultado.getContent().stream()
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
    public AreaResponseDTO obtener(Integer coda) {
        return toDTO(buscar(coda));
    }

    @Override
    @Transactional
    public AreaResponseDTO crear(AreaRequestDTO dto) {
        String nombre = dto.getNombre().trim();
        validarNombreUnico(nombre, null);

        AreaE x = new AreaE();
        x.setNombre(nombre);
        x.setEstado(dto.getEstado() != null ? dto.getEstado() : 1);
        x.setNivel(dto.getNivel() != null ? dto.getNivel() : 1);
        return toDTO(repo.save(x));
    }

    @Override
    @Transactional
    public AreaResponseDTO actualizar(Integer coda, AreaRequestDTO dto) {
        AreaE x = buscar(coda);
        String nombre = dto.getNombre().trim();
        validarNombreUnico(nombre, coda);

        x.setNombre(nombre);
        if (dto.getEstado() != null) {
            x.setEstado(dto.getEstado());
        }
        if (dto.getNivel() != null) {
            x.setNivel(dto.getNivel());
        }
        return toDTO(repo.save(x));
        
    }
    

    // Baja logica (icono B): NO borra la fila
    @Override
    @Transactional
    public void anular(Integer coda) {
        AreaE x = buscar(coda);
        x.setEstado(0);
        repo.save(x);
    }

    // Habilitar (icono H): vuelve a dejar activo lo que estaba de baja
    @Override
    @Transactional
    public void habilitar(Integer coda) {
        AreaE x = buscar(coda);
        x.setEstado(1);
        repo.save(x);
    }

    private AreaE buscar(Integer coda) {
        return repo.findById(coda)
                .orElseThrow(() -> new ResourceNotFoundException("Area no encontrada: " + coda));
    }

    // El nombre no se puede repetir (sin importar mayusculas/minusculas)
    private void validarNombreUnico(String nombre, Integer codActual) {
        repo.findFirstByNombreIgnoreCase(nombre).ifPresent(otro -> {
            if (codActual == null || !otro.getCoda().equals(codActual)) {
                String extra = (otro.getEstado() != null && otro.getEstado() == 0)
                        ? " (esta dada de baja, puede habilitarla)"
                        : "";
                throw new IllegalArgumentException("Ya existe un area con ese nombre: " + nombre + extra);
            }
        });
    }

    private AreaResponseDTO toDTO(AreaE x) {
    	return new AreaResponseDTO(x.getCoda(), x.getNombre(), x.getEstado(), x.getNivel());
    }
}

