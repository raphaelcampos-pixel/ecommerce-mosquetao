package org.acme.dto;

import org.acme.model.Norma;

public record NormaResponseDTO(
    Long id,
    String codigo
) {
    public static NormaResponseDTO valueOf(Norma norma) {
        if (norma == null) {
            return null;
        }
        return new NormaResponseDTO(
            norma.getId(),
            norma.getCodigo()
        );
    }
}
