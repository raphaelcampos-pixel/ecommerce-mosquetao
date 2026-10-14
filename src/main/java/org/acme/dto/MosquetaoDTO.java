package org.acme.dto;

import org.acme.model.Material;
import org.acme.model.Modalidade;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MosquetaoDTO(
                @NotBlank(message = "Preencha o campo 'nome' corretamente.") @Size(min = 2, message = "\nO nome deve ter no minimo 2 caracteres.")
                String nome,

                @NotNull(message = "Preencha o campo 'formato' corretamente.")
                Long formatoId,

                @NotNull(message = "Preencha o campo 'travaSeguranca' corretamente.")
                Long travaSegurancaId,

                @NotNull(message = "Preencha o campo 'gatilho' corretamente.")
                Long gatilhoId,

                @NotNull(message = "Preencha o campo 'marca' corretamente.")
                Long marcaId,

                @NotNull(message = "Preencha o campo 'norma' corretamente.")
                Long normaId,

                @NotNull(message = "Preencha o campo 'fornecedor' corretamente.")
                Long fornecedorId,

                @NotNull(message = "Informe ao menos um material.")
                Material material,

                @NotNull(message = "Preencha o campo 'modalidade' corretamente.")
                Modalidade modalidade) {
}
