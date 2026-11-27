package com.uajms.biblioteca.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TelefonoDTO {
    @NotBlank
    private String numero;
}
