package org.acme.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.acme.model.Pedido;
import org.acme.model.StatusPagamento;

public record PedidoResponseDTO(
    String codigoPed,
    Integer qtdTotal,
    BigDecimal precoTotal,
    Double frete,
    Integer porcentagemFrete,
    String codigoPg,
    BigDecimal valor,
    LocalDateTime data,
    StatusPagamento statusPg
) {
    // public static PedidoResponseDTO valueOf(Pedido pedido){
    //     return new PedidoResponseDTO(
    //         pedido.getCodigoPed(),
    //         pedido.getQtdTotal(),
    //         pedido.getPrecoTotal(), 
    //         pedido.getFrete(), 
    //         pedido.getPorcentagemFrete()
    //     );
    // }
} 
