package org.acme.dto;

public record EnderecoResponseDTO(
        Long id,
        String cep,
        String logradouro,
        String complemento,
        String unidade,
        String bairro,
        Long usuarioId,
        String usuarioNome) {
}
