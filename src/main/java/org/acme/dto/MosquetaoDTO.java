package org.acme.dto;

import java.math.BigDecimal;

import org.acme.model.Material;
import org.acme.model.Modalidade;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MosquetaoDTO(
                @NotBlank(message = "O nome deve ser informado.") 
                @Size(max = 12, message = "O campo 'nome' deve ter no maximo 12 caracteres.")
                String nome,

                @NotNull(message = "O preco deve ser informado.")
                @Size(max = 10, message = "O campo 'preco' deve ter no maximo 10 caracteres.")
                BigDecimal preco,
                
                FormatoDTO formato,

                TravaSegurancaDTO travaSeguranca,

                GatilhoDTO gatilho,

                MarcaDTO marca,

                NormaDTO norma,

                FornecedorDTO fornecedor,

                @NotNull(message = "Informe ao menos um material.")
                Material material,

                @NotNull(message = "A modalidade deve ser informada.")
                Modalidade modalidade) {
}
