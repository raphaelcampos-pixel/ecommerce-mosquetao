package org.acme.dto;

import java.math.BigDecimal;

import org.acme.model.Material;
import org.acme.model.Modalidade;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record MosquetaoDTO(
                @NotBlank(message = "O nome deve ser informado.")
                @Size(max = 12, message = "O campo 'nome' deve ter no maximo 12 caracteres.")
                String nome,

                @NotNull(message = "O preco deve ser informado.")
                @PositiveOrZero(message = "O preco nao pode ser negativo.")
                @Digits(integer = 8, fraction = 2, message = "O preco deve ter no maximo 8 digitos inteiros e 2 casas decimais.")
                BigDecimal preco,

                @Valid
                FormatoDTO formato,

                @Valid
                TravaSegurancaDTO travaSeguranca,

                @Valid
                GatilhoDTO gatilho,

                @Valid
                MarcaDTO marca,

                @Valid
                NormaDTO norma,

                @Valid
                FornecedorDTO fornecedor,

                @Positive(message = "O formatoId deve ser maior que zero.")
                Long formatoId,

                @Positive(message = "O travaSegurancaId deve ser maior que zero.")
                Long travaSegurancaId,

                @Positive(message = "O gatilhoId deve ser maior que zero.")
                Long gatilhoId,

                @Positive(message = "O marcaId deve ser maior que zero.")
                Long marcaId,

                @Positive(message = "O normaId deve ser maior que zero.")
                Long normaId,

                @Positive(message = "O fornecedorId deve ser maior que zero.")
                Long fornecedorId,

                @NotNull(message = "Informe ao menos um material.")
                Material material,

                @NotNull(message = "A modalidade deve ser informada.")
                Modalidade modalidade) {
}
