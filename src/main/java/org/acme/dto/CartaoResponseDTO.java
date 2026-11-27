package org.acme.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.acme.model.StatusPagamento;

public record CartaoResponseDTO(
        Long id,
        Long pedidoId,
        String marca,
        Integer qtdParcelas,
        String codigoPg,
        BigDecimal valor,
        LocalDateTime data,
        StatusPagamento statusPg) {
}
