package com.uajms.biblioteca.service.impl;
import com.uajms.biblioteca.dto.response.PageResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import com.uajms.biblioteca.dto.request.MenuRequestDTO;
import com.uajms.biblioteca.dto.response.MenuAdminResponseDTO;
import com.uajms.biblioteca.dto.response.ProcesoResponseDTO;
import com.uajms.biblioteca.exception.ResourceNotFoundException;
import com.uajms.biblioteca.model.MenuE;
import com.uajms.biblioteca.model.ProcesoE;
import com.uajms.biblioteca.repository.MenuRepo;
import com.uajms.biblioteca.repository.ProcesoRepo;
import com.uajms.biblioteca.service.IMenuAdminService;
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
 * CRUD de Menus: trabaja con MENUS y con la tabla intermedia MEPRO (que procesos tiene cada menu).
 * La tabla PROCESOS es estatica (solo se consulta, no se edita desde aqui).
 */
@Service
public class MenuAdminServiceImpl implements IMenuAdminService {

    @Autowired
    private MenuRepo menuRepo;

    @Autowired
    private ProcesoRepo procesoRepo;

    @Override
    @Transactional(readOnly = true)
    public List<MenuAdminResponseDTO> listar() {
        return menuRepo.findAll(Sort.by("codm")).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public MenuAdminResponseDTO obtener(Integer codm) {
        return toDTO(buscar(codm));
    }

    @Override
    @Transactional
    public MenuAdminResponseDTO crear(MenuRequestDTO dto) {
        String nombre = dto.getNombre().trim();
        if (menuRepo.existsByNombreIgnoreCase(nombre)) {
            throw new IllegalArgumentException("Ya existe un menu con ese nombre: " + nombre);
        }

        MenuE menu = new MenuE();
        menu.setNombre(nombre);
        menu.setEstado(dto.getEstado() != null ? dto.getEstado() : 1);
        menu.setProcesos(resolverProcesos(dto.getIdsProcesos()));
        return toDTO(menuRepo.save(menu));
    }

    @Override
    @Transactional
    public MenuAdminResponseDTO actualizar(Integer codm, MenuRequestDTO dto) {
        MenuE menu = buscar(codm);
        String nombre = dto.getNombre().trim();

        if (!menu.getNombre().equalsIgnoreCase(nombre) && menuRepo.existsByNombreIgnoreCase(nombre)) {
            throw new IllegalArgumentException("Ya existe un menu con ese nombre: " + nombre);
        }

        menu.setNombre(nombre);
        if (dto.getEstado() != null) {
            menu.setEstado(dto.getEstado());
        }
        if (dto.getIdsProcesos() != null) {
            menu.getProcesos().clear();
            menu.getProcesos().addAll(resolverProcesos(dto.getIdsProcesos()));
        }
        return toDTO(menuRepo.save(menu));
    }

    @Override
    @Transactional
    public void anular(Integer codm) {
        MenuE menu = buscar(codm);
        menu.setEstado(0);
        menuRepo.save(menu);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProcesoResponseDTO> listarProcesos() {
        return procesoRepo.findAll(Sort.by("codp")).stream()
                .map(this::toProcesoDTO)
                .collect(Collectors.toList());
    }

    private MenuE buscar(Integer codm) {
        return menuRepo.findById(codm)
                .orElseThrow(() -> new ResourceNotFoundException("Menu no encontrado: " + codm));
    }

    private Set<ProcesoE> resolverProcesos(Set<Integer> ids) {
        Set<ProcesoE> procesos = new HashSet<>();
        if (ids != null && !ids.isEmpty()) {
            procesos.addAll(procesoRepo.findAllById(ids));
        }
        return procesos;
    }

    private ProcesoResponseDTO toProcesoDTO(ProcesoE p) {
        return new ProcesoResponseDTO(p.getCodp(), p.getNombre(), p.getEnlace(), p.getEstado());
    }

    private MenuAdminResponseDTO toDTO(MenuE menu) {
        List<ProcesoResponseDTO> procesos = menu.getProcesos().stream()
                .sorted(Comparator.comparing(ProcesoE::getCodp))
                .map(this::toProcesoDTO)
                .collect(Collectors.toList());
        return new MenuAdminResponseDTO(menu.getCodm(), menu.getNombre(), menu.getEstado(), procesos);
    }

    // B-16: listado con filtro (Enter), Activos / Bajas / Todos y paginador
    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<MenuAdminResponseDTO> buscar(String filtro, Integer estado, int page, int size) {
        String filtroLimpio = (filtro != null) ? filtro.trim() : "";
        int estadoFiltro = (estado != null) ? estado : -1;
        int tamano = Math.min(Math.max(size, 1), 100);
        Page<MenuE> r = menuRepo.buscar(filtroLimpio, estadoFiltro,
                PageRequest.of(Math.max(page, 0), tamano, Sort.by("nombre", "codm")));
        List<MenuAdminResponseDTO> content = r.getContent().stream().map(this::toDTO).collect(Collectors.toList());
        return new PageResponseDTO<>(content, r.getNumber(), r.getSize(), r.getTotalElements(), r.getTotalPages());
    }

    // B-16.4 Habilitar
    @Override
    @Transactional
    public void habilitar(Integer codm) {
        MenuE menu = buscar(codm);
        menu.setEstado(1);
        menuRepo.save(menu);
    }

}
