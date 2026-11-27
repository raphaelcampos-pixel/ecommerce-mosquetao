package org.acme.mapper;

import org.acme.dto.PixDTO;
import org.acme.dto.PixResponseDTO;
import org.acme.model.Pix;

public class PixMapper {

    public static Pix toEntity(PixDTO dto) {
        if (dto == null) {
            return null;
        }

        Pix pix = new Pix();
        pix.setChave(dto.chave());
        pix.setQrCode(dto.qrCode());
        pix.setCodigoPg(dto.codigoPg());
        pix.setValor(dto.valor());
        pix.setData(dto.data());

        return pix;
    }

    public static PixResponseDTO toResponseDTO(Pix pix) {
        if (pix == null) {
            return null;
        }

        return new PixResponseDTO(
                pix.getId(),
                pix.getPedido() != null ? pix.getPedido().getId() : null,
                pix.getChave(),
                pix.getQrCode(),
                pix.getCodigoPg(),
                pix.getValor(),
                pix.getData(),
                pix.getStatusPg());
    }
}
