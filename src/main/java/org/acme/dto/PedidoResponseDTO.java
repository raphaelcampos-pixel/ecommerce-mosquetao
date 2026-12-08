package org.acme.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponseDTO(
        Long id,
        String codigoPed,
        Integer qtdTotal,
        BigDecimal precoTotal,
        Double frete,
        Integer porcentagemFrete,
        Long usuarioId,
        String usuarioNome,
        Long enderecoId,
        String enderecoLogradouro,
        LocalDateTime dataCriacao,
        boolean pago,
        List<ItemPedidoResponseDTO> itens,
        List<PagamentoResponseDTO> pagamentos) {
}
