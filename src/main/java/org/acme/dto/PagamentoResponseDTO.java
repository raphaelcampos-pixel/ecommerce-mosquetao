package org.acme.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.acme.model.StatusPagamento;

public record PagamentoResponseDTO(
        Long id,
        String tipo,
        Long pedidoId,
        String codigoPg,
        BigDecimal valor,
        LocalDateTime data,
        StatusPagamento statusPg) {
}
