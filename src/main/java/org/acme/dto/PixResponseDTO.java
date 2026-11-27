package org.acme.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.acme.model.StatusPagamento;

public record PixResponseDTO(
        Long id,
        Long pedidoId,
        String chave,
        String qrCode,
        String codigoPg,
        BigDecimal valor,
        LocalDateTime data,
        StatusPagamento statusPg) {
}
