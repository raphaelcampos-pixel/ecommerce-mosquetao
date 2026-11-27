package org.acme.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CartaoDTO(
        @NotBlank(message = "A bandeira do cartao deve ser informada.")
        String marca,

        @NotNull(message = "A quantidade de parcelas deve ser informada.")
        @Min(value = 1, message = "A quantidade de parcelas deve ser no minimo 1.")
        Integer qtdParcelas,

        @Size(max = 40, message = "O codigo do pagamento deve ter no maximo 40 caracteres.")
        String codigoPg,

        @NotNull(message = "O valor do pagamento deve ser informado.")
        @Positive(message = "O valor do pagamento deve ser maior que zero.")
        BigDecimal valor,

        LocalDateTime data) {
}
