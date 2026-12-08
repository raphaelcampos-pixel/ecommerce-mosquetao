package org.acme.mapper;

import org.acme.dto.FormatoDTO;
import org.acme.dto.FormatoResponseDTO;
import org.acme.model.Formato;

public class FormatoMapper {

    public static Formato toEntity(FormatoDTO dto) {
        if (dto == null)
            return null;

        Formato formato = new Formato();
        formato.setNome(dto.nome());
        formato.setGeometria(dto.geometria());
        formato.setCargaRuptura(dto.cargaDeRuptura());
        formato.setPrazoDeValidade(dto.prazoDeValidade());
        formato.setPeso(dto.peso());
        formato.setPreco(dto.preco());

        return formato;
    }

    public static FormatoResponseDTO toResponseDTO(Formato formato) {
        if (formato == null)
            return null;

        return new FormatoResponseDTO(
                formato.getId(),
                formato.getNome(),
                formato.getGeometria(),
                formato.getCargaRuptura(),
                formato.getPrazoDeValidade(),
                formato.getPeso(),
                formato.getPreco()
        );
    }
}
