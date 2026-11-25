package org.acme.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.acme.model.Pix;
import org.acme.model.StatusPagamento;

public record PixResponseDTO(
    String chave,
    String qrCode,
    String codigoPg,
    BigDecimal valor,
    LocalDateTime data,
    StatusPagamento statusPg

) {
    public static PixResponseDTO valueOf(Pix pix){
        return new PixResponseDTO(
            pix.getChave(), 
            pix.getQrCode(),
            pix.getCodigoPg(),
            pix.getValor(),
            pix.getData(),
            pix.getStatusPg()
        );
    }
}
