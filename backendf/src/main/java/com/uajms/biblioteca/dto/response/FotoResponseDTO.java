package com.uajms.biblioteca.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Respuesta al subir/eliminar una foto. foto = nombre del archivo ("1.webp") o null si ya no tiene. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FotoResponseDTO {
    private Integer codper;
    private String foto;
}
