package org.acme.service;

import java.util.List;

import org.acme.model.Cartao;
import org.acme.model.StatusPagamento;

public interface CartaoService {

    void update(Long id, Cartao cartao);

    void delete(Long id);

    Cartao findById(Long id);

    List<Cartao> findByMarca(String marca);

    List<Cartao> findByQtdParcelas(Integer qtdParcelas);

    List<Cartao> findByPedido(Long pedidoId);

    List<Cartao> findByStatusPg(StatusPagamento statusPg);

    List<Cartao> findAll();
}
