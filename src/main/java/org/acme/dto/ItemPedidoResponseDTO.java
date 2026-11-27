package org.acme.dto;

import java.math.BigDecimal;

public record ItemPedidoResponseDTO(
        Long id,
        Long mosquetaoId,
        String mosquetaoNome,
        Integer quantidade,
        BigDecimal precoUnit,
        BigDecimal subtotal) {
}
