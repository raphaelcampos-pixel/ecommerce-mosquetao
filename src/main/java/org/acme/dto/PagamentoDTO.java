package org.acme.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.acme.model.StatusPagamento;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PagamentoDTO(
    @NotBlank(message = "O codigo do pagamento deve ser informado.")
    String codigoPg,

    @NotNull(message = "O valor do pagamento deve ser informado.")
    BigDecimal valor,

    @NotNull(message = "A data do pagamento deve ser informada.")
    LocalDateTime data,

    @NotNull(message = "O status do pagamento deve ser informado.")
    StatusPagamento statusPg
) {
}
