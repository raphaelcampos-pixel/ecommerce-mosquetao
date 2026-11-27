package org.acme.mapper;

import org.acme.dto.ItemPedidoDTO;
import org.acme.dto.ItemPedidoResponseDTO;
import org.acme.model.ItemPedido;
import org.acme.model.Mosquetao;
import org.acme.model.Pedido;

public class ItemPedidoMapper {

    public static ItemPedido toEntity(ItemPedidoDTO dto) {
        if (dto == null) {
            return null;
        }

        ItemPedido item = new ItemPedido();
        item.setQuantidade(dto.quantidade());
        item.setPrecoUnit(dto.precoUnit());

        if (dto.pedidoId() != null) {
            Pedido pedido = new Pedido();
            pedido.setId(dto.pedidoId());
            item.setPedido(pedido);
        }

        if (dto.mosquetaoId() != null) {
            Mosquetao mosquetao = new Mosquetao();
            mosquetao.setId(dto.mosquetaoId());
            item.setMosquetao(mosquetao);
        }

        return item;
    }

    public static ItemPedidoResponseDTO toResponseDTO(ItemPedido item) {
        if (item == null) {
            return null;
        }

        return new ItemPedidoResponseDTO(
                item.getId(),
                item.getMosquetao() != null ? item.getMosquetao().getId() : null,
                item.getMosquetao() != null ? item.getMosquetao().getNome() : null,
                item.getQuantidade(),
                item.getPrecoUnit(),
                item.getSubtotal());
    }
}
