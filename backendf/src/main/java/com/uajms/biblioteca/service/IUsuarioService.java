package com.uajms.biblioteca.service;

import com.uajms.biblioteca.dto.request.UsuarioCreateDTO;
import com.uajms.biblioteca.dto.response.UsuarioResponseDTO;

import java.util.List;

public interface IUsuarioService {
    List<UsuarioResponseDTO> listarTodos();
    UsuarioResponseDTO obtenerPorLogin(String login);
    UsuarioResponseDTO crear(UsuarioCreateDTO dto);
    void anular(String login);
}
