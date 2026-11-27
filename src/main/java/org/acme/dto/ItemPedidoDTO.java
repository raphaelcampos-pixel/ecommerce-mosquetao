package org.acme.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ItemPedidoDTO(
        Long pedidoId,

        @NotNull(message = "O mosquetao deve ser informado.")
        Long mosquetaoId,

        @NotNull(message = "A quantidade deve ser informada.")
        @Min(value = 1, message = "A quantidade deve ser no minimo 1.")
        Integer quantidade,

        @Positive(message = "O preco unitario deve ser maior que zero.")
        BigDecimal precoUnit) {
}
