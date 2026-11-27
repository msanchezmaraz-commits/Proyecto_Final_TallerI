package com.uajms.biblioteca.service;

import com.uajms.biblioteca.dto.response.AsignacionItemDTO;
import com.uajms.biblioteca.dto.response.AsignacionPrincipalDTO;
import com.uajms.biblioteca.dto.response.PageResponseDTO;

/**
 * B-17, B-18 y B-19: pantallas de asignacion (lista de la izquierda con radio + lista de la derecha con checks).
 *   tipo "menu-procesos"  -> B-17 (tabla MEPRO)
 *   tipo "rol-menus"      -> B-18 (tabla ROLME)
 *   tipo "usuario-roles"  -> B-19 (tabla ROLUSU)
 */
public interface IAsignacionService {
    PageResponseDTO<AsignacionPrincipalDTO> principales(String tipo, String filtro, int page, int size);
    PageResponseDTO<AsignacionItemDTO> items(String tipo, String id, String filtro, String modo, int page, int size);
    void asignar(String tipo, String id, String itemId, boolean asignado);
}
