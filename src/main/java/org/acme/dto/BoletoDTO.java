package org.acme.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record BoletoDTO(
        @NotBlank(message = "O codigo de barras deve ser informado.")
        @Size(max = 44, message = "O codigo de barras deve ter no maximo 44 caracteres.")
        String codigoBarras,

        @Size(max = 40, message = "O codigo do pagamento deve ter no maximo 40 caracteres.")
        String codigoPg,

        @NotNull(message = "O valor do pagamento deve ser informado.")
        @Positive(message = "O valor do pagamento deve ser maior que zero.")
        BigDecimal valor,

        LocalDateTime data) {
}
