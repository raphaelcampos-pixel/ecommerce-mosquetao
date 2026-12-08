package org.acme.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record FormatoDTO(
    @NotBlank(message = "O nome deve ser informado.")
    @Size(max = 20, message = "O campo 'nome' deve ter no maximo 20 caracteres.")
    String nome,

    @NotBlank(message = "A geometria deve ser informada.")
    @Size(max = 20, message = "O campo 'geometria' deve ter no maximo 20 caracteres.")
    String geometria,

    @NotNull(message = "A cargaDeRuptura deve ser informada.")
    @Positive(message = "A cargaDeRuptura deve ser maior que zero.")
    Long cargaDeRuptura,

    @NotNull(message = "O prazoDeValidade deve ser informado.")
    @Positive(message = "O prazoDeValidade deve ser maior que zero.")
    Long prazoDeValidade,

    @NotNull(message = "O peso deve ser informado.")
    @Positive(message = "O peso deve ser maior que zero.")
    Double peso,

    @NotNull(message = "O preco deve ser informado.")
    @PositiveOrZero(message = "O preco nao pode ser negativo.")
    BigDecimal preco
) {
}
