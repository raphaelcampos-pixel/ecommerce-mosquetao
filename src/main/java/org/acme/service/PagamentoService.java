package org.acme.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.acme.model.Pagamento;
import org.acme.model.StatusPagamento;

public interface PagamentoService {

    <T extends Pagamento> T registrarTentativa(Long pedidoId, T pagamento);

    List<Pagamento> listarPorPedido(Long pedidoId);

    Pagamento buscarPorId(Long id);

    Pagamento atualizarStatus(Long pagamentoId, StatusPagamento novoStatus);
    <T extends Pagamento> T buscarPendenteParaEdicao(Long id, Class<T> tipo);
    void removerTentativa(Long id, Class<? extends Pagamento> tipo);

    List<Pagamento> findByStatus(StatusPagamento statusPg);

    List<Pagamento> findByCodigoPg(String codigoPg);

    List<Pagamento> findByValor(BigDecimal valor);

    List<Pagamento> findByData(LocalDateTime data);

    List<Pagamento> findAll();
}
