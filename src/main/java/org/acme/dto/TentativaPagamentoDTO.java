package org.acme.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record TentativaPagamentoDTO(
        @NotNull Metodo metodo,
        @Size(max = 40) String bandeira,
        @Positive Integer parcelas) {

    public enum Metodo {
        PIX, BOLETO, CARTAO
    }
}
