package org.acme.mapper;

import org.acme.dto.PagamentoResponseDTO;
import org.acme.model.Boleto;
import org.acme.model.Cartao;
import org.acme.model.Pagamento;
import org.acme.model.Pix;

public class PagamentoMapper {

    public static PagamentoResponseDTO toResponseDTO(Pagamento pagamento) {
        if (pagamento == null) {
            return null;
        }

        return new PagamentoResponseDTO(
                pagamento.getId(),
                tipo(pagamento),
                pagamento.getPedido() != null ? pagamento.getPedido().getId() : null,
                pagamento.getCodigoPg(),
                pagamento.getValor(),
                pagamento.getData(),
                pagamento.getStatusPg());
    }

    private static String tipo(Pagamento pagamento) {
        if (pagamento instanceof Cartao) {
            return "CARTAO";
        }
        if (pagamento instanceof Boleto) {
            return "BOLETO";
        }
        if (pagamento instanceof Pix) {
            return "PIX";
        }
        return "PAGAMENTO";
    }
}
