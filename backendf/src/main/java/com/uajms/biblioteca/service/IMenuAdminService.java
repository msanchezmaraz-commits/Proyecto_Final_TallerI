package com.uajms.biblioteca.service;
import com.uajms.biblioteca.dto.response.PageResponseDTO;

import com.uajms.biblioteca.dto.request.MenuRequestDTO;
import com.uajms.biblioteca.dto.response.MenuAdminResponseDTO;
import com.uajms.biblioteca.dto.response.ProcesoResponseDTO;

import java.util.List;

public interface IMenuAdminService {
    List<MenuAdminResponseDTO> listar();
    MenuAdminResponseDTO obtener(Integer codm);
    MenuAdminResponseDTO crear(MenuRequestDTO dto);
    MenuAdminResponseDTO actualizar(Integer codm, MenuRequestDTO dto);
    void anular(Integer codm);
    List<ProcesoResponseDTO> listarProcesos();
    PageResponseDTO<MenuAdminResponseDTO> buscar(String filtro, Integer estado, int page, int size);
    void habilitar(Integer codm);
}
