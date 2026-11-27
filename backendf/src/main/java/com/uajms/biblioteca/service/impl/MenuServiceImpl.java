package com.uajms.biblioteca.service.impl;

import com.uajms.biblioteca.dto.response.GrupoMenuDTO;
import com.uajms.biblioteca.dto.response.OpcionMenuDTO;
import com.uajms.biblioteca.exception.ResourceNotFoundException;
import com.uajms.biblioteca.model.MenuE;
import com.uajms.biblioteca.model.ProcesoE;
import com.uajms.biblioteca.model.RolE;
import com.uajms.biblioteca.repository.RolRepo;
import com.uajms.biblioteca.service.IMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class MenuServiceImpl implements IMenuService {

    @Autowired
    private RolRepo rolRepo;

    @Override
    @Transactional(readOnly = true)
    public List<GrupoMenuDTO> obtenerMenuPorRol(String nombreRol) {
        RolE rol = rolRepo.findByNombreIgnoreCase(nombreRol)
                .orElseThrow(() -> new ResourceNotFoundException("Rol no encontrado: " + nombreRol));

        List<GrupoMenuDTO> resultado = new ArrayList<>();

        // ROLES -> ROLME -> MENUS (los menus que le corresponden a este rol)
        List<MenuE> menus = rol.getMenus().stream()
                .filter(m -> m.getEstado() != null && m.getEstado() == 1)
                .sorted(Comparator.comparing(MenuE::getCodm))
                .toList();

        for (MenuE menu : menus) {
            // MENUS -> MEPRO -> PROCESOS (las opciones/enlaces de cada grupo de menu)
            List<OpcionMenuDTO> opciones = menu.getProcesos().stream()
                    .filter(p -> p.getEstado() != null && p.getEstado() == 1)
                    .sorted(Comparator.comparing(ProcesoE::getCodp))
                    .map(p -> new OpcionMenuDTO(p.getNombre(), p.getEnlace()))
                    .toList();

            resultado.add(new GrupoMenuDTO(menu.getNombre(), opciones));
        }

        return resultado;
    }
}
