package org.acme.dto;

import org.acme.model.Marca;

public record MarcaResponseDTO(
        String nome
) {

public static MarcaResponseDTO valueOf(Marca marca) {
        return new MarcaResponseDTO(
                marca.getNome()
        );
    }
}
