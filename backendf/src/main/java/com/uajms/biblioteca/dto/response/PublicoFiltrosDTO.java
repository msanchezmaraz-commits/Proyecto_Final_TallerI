package com.uajms.biblioteca.dto.response;

import java.util.List;

public record PublicoFiltrosDTO(List<ComboDTO> areas, List<ComboDTO> editoriales, List<ComboDTO> tipos) {}
