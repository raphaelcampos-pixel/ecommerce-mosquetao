package org.acme.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record PixDTO(
        @NotBlank(message = "A chave Pix deve ser informada.")
        @Size(max = 77, message = "A chave Pix deve ter no maximo 77 caracteres.")
        String chave,

        @NotBlank(message = "O QR Code deve ser informado.")
        String qrCode,

        @Size(max = 40, message = "O codigo do pagamento deve ter no maximo 40 caracteres.")
        String codigoPg,

        @NotNull(message = "O valor do pagamento deve ser informado.")
        @Positive(message = "O valor do pagamento deve ser maior que zero.")
        BigDecimal valor,

        LocalDateTime data) {
}
