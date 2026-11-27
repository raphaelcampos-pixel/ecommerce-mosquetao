package org.acme.service;

import java.util.List;

import org.acme.model.Pix;
import org.acme.model.StatusPagamento;

public interface PixService {

    void update(Long id, Pix pix);

    void delete(Long id);

    Pix findById(Long id);

    List<Pix> findByChave(String chave);

    List<Pix> findByPedido(Long pedidoId);

    List<Pix> findByStatusPg(StatusPagamento statusPg);

    List<Pix> findAll();
}
