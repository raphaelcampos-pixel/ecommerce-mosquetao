package org.acme.dto;

import org.acme.model.Fornecedor;

public record FornecedorResponseDTO(
        String nome,
        String cnpj,
        String telefone
) {

    public static FornecedorResponseDTO valueOf(Fornecedor fornecedor) {
        return new FornecedorResponseDTO(
                fornecedor.getNome(),
                fornecedor.getCnpj(),
                fornecedor.getTelefone()
        );
    }

}