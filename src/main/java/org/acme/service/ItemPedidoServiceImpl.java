package org.acme.service;

import java.util.List;

import org.acme.exception.BusinessValidationException;
import org.acme.exception.ViolationDetail;
import org.acme.model.ItemPedido;
import org.acme.model.Mosquetao;
import org.acme.model.Pedido;
import org.acme.repository.ItemPedidoRepository;
import org.acme.repository.MosquetaoRepository;
import org.acme.repository.PedidoRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class ItemPedidoServiceImpl implements ItemPedidoService {

    @Inject
    ItemPedidoRepository repository;

    @Inject
    PedidoRepository pedidoRepository;

    @Inject
    MosquetaoRepository mosquetaoRepository;

    @Override
    @Transactional
    public ItemPedido create(ItemPedido item) {
        if (item == null || item.getPedido() == null || item.getPedido().getId() == null) {
            throw new BusinessValidationException(
                    Response.Status.BAD_REQUEST,
                    "O pedido do item deve ser informado.",
                    List.of(new ViolationDetail("pedidoId", "Pedido nao informado.")));
        }

        if (item.getMosquetao() == null || item.getMosquetao().getId() == null) {
            throw new BusinessValidationException(
                    Response.Status.BAD_REQUEST,
                    "O mosquetao do item deve ser informado.",
                    List.of(new ViolationDetail("mosquetaoId", "Mosquetao nao informado.")));
        }

        Pedido pedido = pedidoRepository.findById(item.getPedido().getId());
        if (pedido == null) {
            throw new NotFoundException("Pedido nao encontrado para o id " + item.getPedido().getId() + ".");
        }

        Mosquetao mosquetao = mosquetaoRepository.findById(item.getMosquetao().getId());
        if (mosquetao == null) {
            throw new NotFoundException("Mosquetao nao encontrado para o id " + item.getMosquetao().getId() + ".");
        }

        item.setPedido(pedido);
        item.setMosquetao(mosquetao);
        if (item.getPrecoUnit() == null) {
            item.setPrecoUnit(mosquetao.getPreco());
        }

        pedido.adicionarItem(item);
        pedido.recalcularTotais();
        repository.persist(item);

        return item;
    }

    @Override
    @Transactional
    public ItemPedido update(Long id, ItemPedido item) {
        ItemPedido itemNovo = findById(id);

        if (item.getMosquetao() != null && item.getMosquetao().getId() != null) {
            Mosquetao mosquetao = mosquetaoRepository.findById(item.getMosquetao().getId());
            if (mosquetao == null) {
                throw new NotFoundException(
                        "Mosquetao nao encontrado para o id " + item.getMosquetao().getId() + ".");
            }
            itemNovo.setMosquetao(mosquetao);
        }

        itemNovo.setQuantidade(item.getQuantidade());
        itemNovo.setPrecoUnit(item.getPrecoUnit() != null
                ? item.getPrecoUnit()
                : itemNovo.getMosquetao().getPreco());

        if (itemNovo.getPedido() != null) {
            itemNovo.getPedido().recalcularTotais();
        }

        return itemNovo;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        ItemPedido item = findById(id);
        Pedido pedido = item.getPedido();

        if (pedido != null) {
            pedido.removerItem(item);
            pedido.recalcularTotais();
        }

        repository.delete(item);
    }

    @Override
    public ItemPedido findById(Long id) {
        ItemPedido item = repository.findById(id);
        if (item == null) {
            throw new NotFoundException("Item de pedido nao encontrado para o id " + id + ".");
        }
        return item;
    }

    @Override
    public List<ItemPedido> findByPedido(Long pedidoId) {
        if (pedidoRepository.findById(pedidoId) == null) {
            throw new NotFoundException("Pedido nao encontrado para o id " + pedidoId + ".");
        }
        return repository.findByPedido(pedidoId);
    }

    @Override
    public List<ItemPedido> findAll() {
        return repository.listAll();
    }
}
