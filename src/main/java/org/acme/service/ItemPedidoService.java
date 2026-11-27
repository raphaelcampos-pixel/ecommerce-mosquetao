package org.acme.service;

import java.util.List;

import org.acme.model.ItemPedido;

public interface ItemPedidoService {

    ItemPedido create(ItemPedido item);

    ItemPedido update(Long id, ItemPedido item);

    void delete(Long id);

    ItemPedido findById(Long id);

    List<ItemPedido> findByPedido(Long pedidoId);

    List<ItemPedido> findAll();
}
