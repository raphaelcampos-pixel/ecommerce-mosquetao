package org.acme.mapper;

import org.acme.dto.FornecedorDTO;
import org.acme.dto.FornecedorResponseDTO;
import org.acme.model.Fornecedor;

public class FornecedorMapper {

    public static Fornecedor toEntity(FornecedorDTO dto) {
        if (dto == null)
            return null;

        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setNome(dto.nome());
        fornecedor.setCnpj(dto.cnpj());
        fornecedor.setTelefone(dto.telefone());

        return fornecedor;
    }

    public static FornecedorResponseDTO toResponseDTO(Fornecedor fornecedor) {
        if (fornecedor == null)
            return null;

        return new FornecedorResponseDTO(
                fornecedor.getId(),
                fornecedor.getNome(),
                fornecedor.getCnpj(),
                fornecedor.getTelefone()
        );
    }
}
