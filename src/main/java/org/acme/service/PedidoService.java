package org.acme.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.acme.model.Pedido;
import org.acme.model.StatusPagamento;

public interface PedidoService {
    Pedido create(Pedido pedido);
    void update(Long id, Pedido pedido);
    void delete(Long id);
    Pedido findById(Long id);
    List<Pedido> findByCodigoPed(String codigo);
    List<Pedido> findByQtdTotal(Integer qtdTotal);
    List<Pedido> findByPrecoTotal(BigDecimal precoTotal);
    List<Pedido> findByFrete(Double frete);
    List<Pedido> findByPorcentagemFrete(Integer porcentagemFrete);
    List<Pedido> findByCodigoPg(String codigoPg);
    List<Pedido> findByValor(BigDecimal valor);
    List<Pedido> findByData(LocalDateTime data);
    List<Pedido> findByStatusPg(StatusPagamento statusPg);
    List<Pedido> findAll();
}
