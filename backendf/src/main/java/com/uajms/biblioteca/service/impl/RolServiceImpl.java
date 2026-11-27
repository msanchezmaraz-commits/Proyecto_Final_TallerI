package com.uajms.biblioteca.service.impl;
import com.uajms.biblioteca.dto.response.PageResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import com.uajms.biblioteca.dto.request.RolRequestDTO;
import com.uajms.biblioteca.dto.response.MenuResumenDTO;
import com.uajms.biblioteca.dto.response.RolResponseDTO;
import com.uajms.biblioteca.exception.ResourceNotFoundException;
import com.uajms.biblioteca.model.MenuE;
import com.uajms.biblioteca.model.RolE;
import com.uajms.biblioteca.repository.MenuRepo;
import com.uajms.biblioteca.repository.RolRepo;
import com.uajms.biblioteca.service.IRolService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * CRUD de Roles: trabaja con ROLES y con la tabla intermedia ROLME (que menus ve cada rol).
 */
@Service
public class RolServiceImpl implements IRolService {

    @Autowired
    private RolRepo rolRepo;

    @Autowired
    private MenuRepo menuRepo;

    @Override
    @Transactional(readOnly = true)
    public List<RolResponseDTO> listar() {
        return rolRepo.findAll(Sort.by("codr")).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public RolResponseDTO obtener(Integer codr) {
        return toDTO(buscar(codr));
    }

    @Override
    @Transactional
    public RolResponseDTO crear(RolRequestDTO dto) {
        String nombre = dto.getNombre().trim().toUpperCase();
        if (rolRepo.existsByNombreIgnoreCase(nombre)) {
            throw new IllegalArgumentException("Ya existe un rol con ese nombre: " + nombre);
        }

        RolE rol = new RolE();
        rol.setNombre(nombre);
        rol.setEstado(dto.getEstado() != null ? dto.getEstado() : 1);
        rol.setMenus(resolverMenus(dto.getIdsMenus()));
        return toDTO(rolRepo.save(rol));
    }

    @Override
    @Transactional
    public RolResponseDTO actualizar(Integer codr, RolRequestDTO dto) {
        RolE rol = buscar(codr);
        String nombre = dto.getNombre().trim().toUpperCase();

        if (!rol.getNombre().equalsIgnoreCase(nombre) && rolRepo.existsByNombreIgnoreCase(nombre)) {
            throw new IllegalArgumentException("Ya existe un rol con ese nombre: " + nombre);
        }

        rol.setNombre(nombre);
        if (dto.getEstado() != null) {
            rol.setEstado(dto.getEstado());
        }
        if (dto.getIdsMenus() != null) {
            rol.getMenus().clear();
            rol.getMenus().addAll(resolverMenus(dto.getIdsMenus()));
        }
        return toDTO(rolRepo.save(rol));
    }

    @Override
    @Transactional
    public void anular(Integer codr) {
        RolE rol = buscar(codr);
        rol.setEstado(0);
        rolRepo.save(rol);
    }

    private RolE buscar(Integer codr) {
        return rolRepo.findById(codr)
                .orElseThrow(() -> new ResourceNotFoundException("Rol no encontrado: " + codr));
    }

    private Set<MenuE> resolverMenus(Set<Integer> ids) {
        Set<MenuE> menus = new HashSet<>();
        if (ids != null && !ids.isEmpty()) {
            menus.addAll(menuRepo.findAllById(ids));
        }
        return menus;
    }

    private RolResponseDTO toDTO(RolE rol) {
        List<MenuResumenDTO> menus = rol.getMenus().stream()
                .sorted(Comparator.comparing(MenuE::getCodm))
                .map(m -> new MenuResumenDTO(m.getCodm(), m.getNombre()))
                .collect(Collectors.toList());
        return new RolResponseDTO(rol.getCodr(), rol.getNombre(), rol.getEstado(), menus);
    }

    // B-15: listado con filtro (Enter), Activos / Bajas / Todos y paginador
    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<RolResponseDTO> buscar(String filtro, Integer estado, int page, int size) {
        String filtroLimpio = (filtro != null) ? filtro.trim() : "";
        int estadoFiltro = (estado != null) ? estado : -1;
        int tamano = Math.min(Math.max(size, 1), 100);
        Page<RolE> r = rolRepo.buscar(filtroLimpio, estadoFiltro,
                PageRequest.of(Math.max(page, 0), tamano, Sort.by("nombre", "codr")));
        List<RolResponseDTO> content = r.getContent().stream().map(this::toDTO).collect(Collectors.toList());
        return new PageResponseDTO<>(content, r.getNumber(), r.getSize(), r.getTotalElements(), r.getTotalPages());
    }

    // B-15.4 Habilitar
    @Override
    @Transactional
    public void habilitar(Integer codr) {
        RolE rol = buscar(codr);
        rol.setEstado(1);
        rolRepo.save(rol);
    }

}
