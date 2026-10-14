package org.acme.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FornecedorDTO(

@NotBlank(message = "Preencha o campo 'nome' corretamente.") @Size(min = 2, message = "\nO nome deve ter no minimo 2 caracteres.")
        String nome
) {

}