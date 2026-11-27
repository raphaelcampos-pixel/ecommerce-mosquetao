package org.acme.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.acme.model.StatusPagamento;

public record BoletoResponseDTO(
        Long id,
        Long pedidoId,
        String codigoPg,
        String codigoBarras,
        BigDecimal valor,
        LocalDateTime data,
        StatusPagamento statusPg) {
}
