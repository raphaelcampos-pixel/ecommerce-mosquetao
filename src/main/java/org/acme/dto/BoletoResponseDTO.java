package org.acme.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.acme.model.Boleto;
import org.acme.model.StatusPagamento;

public record BoletoResponseDTO(
    String codigoPg,
    String codigoBarras,
    BigDecimal valor,
    LocalDateTime data,
    StatusPagamento statusPg
) {
    public static BoletoResponseDTO valueOf(Boleto boleto){
        return new BoletoResponseDTO(
            boleto.getCodigoPg(), 
            boleto.getCodigoBarras(), 
            boleto.getValor(), 
            boleto.getData(),
            boleto.getStatusPg()
        );
    }
}
