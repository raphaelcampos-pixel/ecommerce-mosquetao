package org.acme.mapper;

import org.acme.dto.PedidoDTO;
import org.acme.dto.PedidoResponseDTO;
import org.acme.model.Pedido;

public class PedidoMapper {

    public static Pedido toEntity(PedidoDTO dto) {
        if (dto == null)
            return null;

        Pedido pedido = new Pedido();
        pedido.setCodigoPed(dto.codigoPed());
        pedido.setQtdTotal(dto.qtdTotal());
        pedido.setPrecoTotal(dto.precoTotal());
        pedido.setFrete(dto.frete());
        pedido.setPorcentagemFrete(dto.porcentagemFrete());

        return pedido;
    }

    public static PedidoResponseDTO toResponseDTO(Pedido pedido) {
        if (pedido == null)
            return null;

        // O Pedido ainda nao possui relacionamento com Pagamento,
        // por isso os dados de pagamento do response ficam nulos.
        return new PedidoResponseDTO(
                pedido.getCodigoPed(),
                pedido.getQtdTotal(),
                pedido.getPrecoTotal(),
                pedido.getFrete(),
                pedido.getPorcentagemFrete(),
                null,
                null,
                null,
                null
        );
    }
}
