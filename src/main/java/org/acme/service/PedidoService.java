package org.acme.service;

import java.math.BigDecimal;
import java.util.List;

import org.acme.model.Pedido;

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

    List<Pedido> findByUsuarioId(Long usuarioId);

    List<Pedido> findByEnderecoId(Long enderecoId);

    List<Pedido> findAll();
}
