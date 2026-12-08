package org.acme.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CompraDTO(
        @NotNull @Positive Long enderecoId,
        @NotEmpty List<@NotNull @Valid Item> itens) {

    public record Item(@NotNull @Positive Long mosquetaoId, @NotNull @Positive Integer quantidade) {
    }
}
