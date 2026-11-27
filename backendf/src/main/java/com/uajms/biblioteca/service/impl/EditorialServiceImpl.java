package com.uajms.biblioteca.service.impl;

import com.uajms.biblioteca.dto.request.EditorialRequestDTO;
import com.uajms.biblioteca.dto.response.EditorialResponseDTO;
import com.uajms.biblioteca.dto.response.PageResponseDTO;
import com.uajms.biblioteca.exception.ResourceNotFoundException;
import com.uajms.biblioteca.model.EditorialE;
import com.uajms.biblioteca.repository.EditorialRepo;
import com.uajms.biblioteca.service.IEditorialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/** Gestion de Editoriales (B-7 Gestion Editoriales): tabla EDITORIALES. */
@Service
public class EditorialServiceImpl implements IEditorialService {

    @Autowired
    private EditorialRepo repo;

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<EditorialResponseDTO> listar(String filtro, Integer estado, int page, int size) {
        // Nunca se envian null a la consulta (ver comentario en EditorialRepo.buscar)
        String filtroLimpio = (filtro != null) ? filtro.trim() : "";
        int estadoFiltro = (estado != null) ? estado : -1;
        int tamano = Math.min(Math.max(size, 1), 100);

        Page<EditorialE> resultado = repo.buscar(
                filtroLimpio, estadoFiltro,
                PageRequest.of(Math.max(page, 0), tamano, Sort.by("nombre", "code"))
        );

        List<EditorialResponseDTO> content = resultado.getContent().stream()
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
    public EditorialResponseDTO obtener(Integer code) {
        return toDTO(buscar(code));
    }

    @Override
    @Transactional
    public EditorialResponseDTO crear(EditorialRequestDTO dto) {
        String nombre = dto.getNombre().trim();
        validarNombreUnico(nombre, null);

        EditorialE x = new EditorialE();
        x.setNombre(nombre);
        x.setEstado(dto.getEstado() != null ? dto.getEstado() : 1);
        return toDTO(repo.save(x));
    }

    @Override
    @Transactional
    public EditorialResponseDTO actualizar(Integer code, EditorialRequestDTO dto) {
        EditorialE x = buscar(code);
        String nombre = dto.getNombre().trim();
        validarNombreUnico(nombre, code);

        x.setNombre(nombre);
        if (dto.getEstado() != null) {
            x.setEstado(dto.getEstado());
        }
        return toDTO(repo.save(x));
    }

    // Baja logica (icono B): NO borra la fila
    @Override
    @Transactional
    public void anular(Integer code) {
        EditorialE x = buscar(code);
        x.setEstado(0);
        repo.save(x);
    }

    // Habilitar (icono H): vuelve a dejar activo lo que estaba de baja
    @Override
    @Transactional
    public void habilitar(Integer code) {
        EditorialE x = buscar(code);
        x.setEstado(1);
        repo.save(x);
    }

    private EditorialE buscar(Integer code) {
        return repo.findById(code)
                .orElseThrow(() -> new ResourceNotFoundException("Editorial no encontrada: " + code));
    }

    // El nombre no se puede repetir (sin importar mayusculas/minusculas)
    private void validarNombreUnico(String nombre, Integer codActual) {
        repo.findFirstByNombreIgnoreCase(nombre).ifPresent(otro -> {
            if (codActual == null || !otro.getCode().equals(codActual)) {
                String extra = (otro.getEstado() != null && otro.getEstado() == 0)
                        ? " (esta dada de baja, puede habilitarla)"
                        : "";
                throw new IllegalArgumentException("Ya existe una editorial con ese nombre: " + nombre + extra);
            }
        });
    }

    private EditorialResponseDTO toDTO(EditorialE x) {
        return new EditorialResponseDTO(x.getCode(), x.getNombre(), x.getEstado());
    }
}
