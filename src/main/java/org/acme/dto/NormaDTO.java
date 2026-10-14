package org.acme.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NormaDTO(
    @NotBlank(message = "Preencha o campo 'norma' corretamente") @Size (min = 2, message = "O campo 'norma' deve ter no minimo 2 caracteres")
    String codigo
) {

}  
