package org.acme.dto;

import org.acme.model.Norma;

public record NormaResponseDTO(
    String codigo
) {
    public static NormaResponseDTO valueOf(Norma norma){
        return new NormaResponseDTO(
            norma.getCodigo()
        );
    }
}
