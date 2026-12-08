package org.acme.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record PedidoDTO(
        @NotBlank(message = "O codigo do pedido deve ser informado.")
        @Size(max = 20, message = "O campo 'codigoPed' deve ter no maximo 20 caracteres.")
        String codigoPed,

        @PositiveOrZero(message = "O frete nao pode ser negativo.")
        Double frete,

        @Min(value = 0, message = "A porcentagem do frete nao pode ser negativa.")
        @Max(value = 100, message = "A porcentagem do frete deve ser no maximo 100.")
        Integer porcentagemFrete,

        @NotNull(message = "O usuario do pedido deve ser informado.")
        Long usuarioId,

        @NotNull(message = "O endereco de entrega deve ser informado.")
        Long enderecoId,

        @NotEmpty(message = "O pedido deve ter ao menos um item.")
        List<@NotNull @Valid ItemPedidoDTO> itens) {
}
