package com.uajms.biblioteca.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/** Respuesta paginada para la pantalla B-4 (paginador [9], 15 elementos por pagina). */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PersonaPageResponseDTO {
    private List<PersonaResponseDTO> content;
    private int page;          // pagina actual, empieza en 0
    private int size;          // elementos por pagina
    private long totalElements;
    private int totalPages;
}
