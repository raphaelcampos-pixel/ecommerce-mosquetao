package org.acme.mapper;

import org.acme.dto.BoletoDTO;
import org.acme.dto.BoletoResponseDTO;
import org.acme.model.Boleto;

public class BoletoMapper {

    public static Boleto toEntity(BoletoDTO dto) {
        if (dto == null) {
            return null;
        }

        Boleto boleto = new Boleto();
        boleto.setCodigoPg(dto.codigoPg());
        boleto.setCodigoBarras(dto.codigoBarras());
        boleto.setValor(dto.valor());
        boleto.setData(dto.data());

        return boleto;
    }

    public static BoletoResponseDTO toResponseDTO(Boleto boleto) {
        if (boleto == null) {
            return null;
        }

        return new BoletoResponseDTO(
                boleto.getId(),
                boleto.getPedido() != null ? boleto.getPedido().getId() : null,
                boleto.getCodigoPg(),
                boleto.getCodigoBarras(),
                boleto.getValor(),
                boleto.getData(),
                boleto.getStatusPg());
    }
}
