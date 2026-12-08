package org.acme.mapper;

import org.acme.dto.ItemPedidoDTO;
import org.acme.dto.PedidoDTO;
import org.acme.dto.PedidoResponseDTO;
import org.acme.model.Endereco;
import org.acme.model.Pedido;
import org.acme.model.Usuario;

public class PedidoMapper {

    public static Pedido toEntity(PedidoDTO dto) {
        if (dto == null) {
            return null;
        }

        Pedido pedido = new Pedido();
        pedido.setCodigoPed(dto.codigoPed());
        pedido.setFrete(dto.frete());
        pedido.setPorcentagemFrete(dto.porcentagemFrete());

        if (dto.usuarioId() != null) {
            Usuario usuario = new Usuario();
            usuario.setId(dto.usuarioId());
            pedido.setUsuario(usuario);
        }

        if (dto.enderecoId() != null) {
            Endereco endereco = new Endereco();
            endereco.setId(dto.enderecoId());
            pedido.setEndereco(endereco);
        }

        if (dto.itens() != null) {
            for (ItemPedidoDTO itemDTO : dto.itens()) {
                pedido.adicionarItem(ItemPedidoMapper.toEntity(itemDTO));
            }
        }

        return pedido;
    }

    public static PedidoResponseDTO toResponseDTO(Pedido pedido) {
        if (pedido == null) {
            return null;
        }

        return new PedidoResponseDTO(
                pedido.getId(),
                pedido.getCodigoPed(),
                pedido.getQtdTotal(),
                pedido.getPrecoTotal(),
                pedido.getFrete(),
                pedido.getPorcentagemFrete(),
                pedido.getUsuario() != null ? pedido.getUsuario().getId() : null,
                pedido.getUsuario() != null ? pedido.getUsuario().getNome() : null,
                pedido.getEndereco() != null ? pedido.getEndereco().getId() : null,
                pedido.getEndereco() != null ? pedido.getEndereco().getLogradouro() : null,
                pedido.getDataCriacao(),
                pedido.possuiPagamentoAprovado(),
                pedido.getItens().stream().map(ItemPedidoMapper::toResponseDTO).toList(),
                pedido.getPagamentos().stream().map(PagamentoMapper::toResponseDTO).toList());
    }
}
