package org.acme.dto;

import org.acme.model.Fornecedor;

public record FornecedorResponseDTO(
        String nome
) {

    public static FornecedorResponseDTO valueOf(Fornecedor fornecedor) {
        return new FornecedorResponseDTO(
                fornecedor.getNome()
        );
    }

}