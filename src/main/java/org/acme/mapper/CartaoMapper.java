package org.acme.mapper;

import org.acme.dto.CartaoDTO;
import org.acme.dto.CartaoResponseDTO;
import org.acme.model.Cartao;

public class CartaoMapper {

    public static Cartao toEntity(CartaoDTO dto) {
        if (dto == null) {
            return null;
        }

        Cartao cartao = new Cartao();
        cartao.setMarca(dto.marca());
        cartao.setQtdParcelas(dto.qtdParcelas());
        cartao.setCodigoPg(dto.codigoPg());
        cartao.setValor(dto.valor());
        cartao.setData(dto.data());

        return cartao;
    }

    public static CartaoResponseDTO toResponseDTO(Cartao cartao) {
        if (cartao == null) {
            return null;
        }

        return new CartaoResponseDTO(
                cartao.getId(),
                cartao.getPedido() != null ? cartao.getPedido().getId() : null,
                cartao.getMarca(),
                cartao.getQtdParcelas(),
                cartao.getCodigoPg(),
                cartao.getValor(),
                cartao.getData(),
                cartao.getStatusPg());
    }
}
