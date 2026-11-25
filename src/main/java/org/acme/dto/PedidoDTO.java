package org.acme.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.acme.model.StatusPagamento;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PedidoDTO(
    @NotBlank (message = "O codigo deve ser informado.")
    @Size (max = 20, message = "O campo 'codigo' deve ter no maximo 20 caracteres.")
    String codigoPed,

    @NotNull (message = "A qtdTotal deve ser informada.")
    Integer qtdTotal,

    @NotNull (message = "O precoTotal deve ser informado.")
    BigDecimal precoTotal,

    @NotNull (message = "O frete deve ser informado.")
    @Size (min = 3, max = 10, message = "O campo 'frete' deve ter no maximo 10 caracteres.")
    Double frete,

    @NotNull (message = "A porcentagemFrete deve ser informada.")
    @Size (max = 3, message = "O campo 'porcentagemFrete' deve ter no maximo 20 caracteres.")
    Integer porcentagemFrete,

    PagamentoDTO pagamento
) {
} 
