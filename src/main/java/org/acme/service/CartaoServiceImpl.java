package org.acme.service;

import java.util.List;

import org.acme.exception.BusinessValidationException;
import org.acme.exception.ViolationDetail;
import org.acme.model.Cartao;
import org.acme.model.StatusPagamento;
import org.acme.repository.CartaoRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class CartaoServiceImpl implements CartaoService {

    @Inject
    CartaoRepository repository;

    @Override
    @Transactional
    public void update(Long id, Cartao cartao) {
        Cartao cartaoNovo = findById(id);
        cartaoNovo.setMarca(cartao.getMarca());
        cartaoNovo.setQtdParcelas(cartao.getQtdParcelas());
        cartaoNovo.setValor(cartao.getValor());

        if (cartao.getCodigoPg() != null) {
            cartaoNovo.setCodigoPg(cartao.getCodigoPg());
        }
        if (cartao.getData() != null) {
            cartaoNovo.setData(cartao.getData());
        }
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Cartao cartao = findById(id);
        if (cartao.getStatusPg() == StatusPagamento.APROVADO) {
            throw new BusinessValidationException(
                    Response.Status.CONFLICT,
                    "Pagamento aprovado nao pode ser removido.",
                    List.of(new ViolationDetail("pagamento", "Pagamento aprovado e imutavel.")));
        }
        repository.delete(cartao);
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
