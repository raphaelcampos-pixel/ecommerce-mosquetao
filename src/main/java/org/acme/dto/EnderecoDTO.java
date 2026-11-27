package org.acme.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EnderecoDTO(
        @NotBlank(message = "O cep deve ser informado.")
        @Size(max = 9, message = "O campo 'cep' deve ter no maximo 9 caracteres.")
        String cep,

        @NotBlank(message = "O logradouro deve ser informado.")
        String logradouro,

        String complemento,

        String unidade,

        @NotBlank(message = "O bairro deve ser informado.")
        String bairro,

        Long usuarioId) {
}
