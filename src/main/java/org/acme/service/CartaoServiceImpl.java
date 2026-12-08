package org.acme.service;

import java.util.List;

import org.acme.model.Cartao;
import org.acme.model.StatusPagamento;
import org.acme.repository.CartaoRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class CartaoServiceImpl implements CartaoService {

    @Inject
    CartaoRepository repository;

    @Inject
    PagamentoService pagamentos;

    @Override
    @Transactional
    public void update(Long id, Cartao cartao) {
        Cartao cartaoNovo = pagamentos.buscarPendenteParaEdicao(id, Cartao.class);
        cartaoNovo.setMarca(cartao.getMarca());
        cartaoNovo.setQtdParcelas(cartao.getQtdParcelas());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        pagamentos.removerTentativa(id, Cartao.class);
    }

    @Override
    public Cartao findById(Long id) {
        Cartao cartao = repository.findById(id);
        if (cartao == null) {
            throw new NotFoundException("Cartao nao encontrado para o id " + id + ".");
        }
        return cartao;
    }

    @Override
    public List<Cartao> findByMarca(String marca) {
        return repository.findByMarca(marca);
    }

    @Override
    public List<Cartao> findByQtdParcelas(Integer qtdParcelas) {
        return repository.findByQtdParcelas(qtdParcelas);
    }

    @Override
    public List<Cartao> findByPedido(Long pedidoId) {
        return repository.findByPedido(pedidoId);
    }

    @Override
    public List<Cartao> findByStatusPg(StatusPagamento statusPg) {
        return repository.findByStatusPagamento(statusPg);
    }

    @Override
    public List<Cartao> findAll() {
        return repository.listAll();
    }
}
