package org.acme.mapper;

import org.acme.dto.MarcaDTO;
import org.acme.dto.MarcaResponseDTO;
import org.acme.model.Marca;

public class MarcaMapper {

    public static Marca toEntity(MarcaDTO dto) {
        if (dto == null)
            return null;

        Marca marca = new Marca();
        marca.setNome(dto.nome());

        return marca;
    }

    public static MarcaResponseDTO toResponseDTO(Marca marca) {
        if (marca == null)
            return null;

        return new MarcaResponseDTO(
                marca.getId(),
                marca.getNome()
        );
    }
}
