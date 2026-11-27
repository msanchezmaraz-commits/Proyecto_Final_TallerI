package com.uajms.biblioteca.service;

import com.uajms.biblioteca.dto.response.ComboDTO;

import java.util.List;

/** Listas desplegables (combos) de las pantallas de gestion. Solo registros activos. */
public interface IComboService {
    List<ComboDTO> areas();
    List<ComboDTO> editoriales();
    List<ComboDTO> tipos(boolean soloDigitales);
    List<ComboDTO> autores();
}
