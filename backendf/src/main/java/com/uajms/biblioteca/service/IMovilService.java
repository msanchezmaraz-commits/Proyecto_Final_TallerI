package com.uajms.biblioteca.service;

import com.uajms.biblioteca.dto.response.MovilPrestamoDTO;

import java.util.List;

public interface IMovilService {
    /** Prestamos de libros del usuario conectado (con sus libros). */
    List<MovilPrestamoDTO> misPrestamos(String login);
}
