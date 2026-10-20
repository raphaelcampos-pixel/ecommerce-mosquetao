package org.acme.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FornecedorDTO(

@NotBlank(message = "Preencha o campo 'nome' corretamente.") @Size(min = 2, message = "\nO nome deve ter no minimo 2 caracteres.")
        String nome,
@NotBlank(message = "Preencha o campo 'cnpj' corretamente.") @Size(min = 14, max = 14, message = "\nO cnpj deve ter 14 caracteres.")
        String cnpj,
@NotBlank(message = "Preencha o campo 'telefone' corretamente.") @Size(min = 10, max = 11, message = "\nO telefone deve ter entre 10 e 11 caracteres.")
        String telefone

) {

}