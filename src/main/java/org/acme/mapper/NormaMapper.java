package org.acme.mapper;

import org.acme.dto.NormaDTO;
import org.acme.dto.NormaResponseDTO;
import org.acme.model.Norma;

public class NormaMapper {

    public static Norma toEntity(NormaDTO dto) {
        if (dto == null)
            return null;

        Norma norma = new Norma();
        norma.setCodigo(dto.codigo());

        return norma;
    }

    public static NormaResponseDTO toResponseDTO(Norma norma) {
        if (norma == null)
            return null;

        return new NormaResponseDTO(
                norma.getId(),
                norma.getCodigo()
        );
    }
}
