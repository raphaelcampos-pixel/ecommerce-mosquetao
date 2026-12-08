package org.acme.service;

import java.util.List;

import org.acme.model.Pix;
import org.acme.model.StatusPagamento;
import org.acme.repository.PixRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class PixServiceImpl implements PixService {

    @Inject
    PixRepository repository;

    @Inject
    PagamentoService pagamentos;

    @Override
    @Transactional
    public void update(Long id, Pix pix) {
        Pix pixNovo = pagamentos.buscarPendenteParaEdicao(id, Pix.class);
        pixNovo.setChave(pix.getChave());
        pixNovo.setQrCode(pix.getQrCode());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        pagamentos.removerTentativa(id, Pix.class);
    }

    @Override
    public Pix findById(Long id) {
        Pix pix = repository.findById(id);
        if (pix == null) {
            throw new NotFoundException("Pix nao encontrado para o id " + id + ".");
        }
        return pix;
    }

    @Override
    public List<Pix> findByChave(String chave) {
        return repository.findByChave(chave);
    }

    @Override
    public List<Pix> findByPedido(Long pedidoId) {
        return repository.findByPedido(pedidoId);
    }

    @Override
    public List<Pix> findByStatusPg(StatusPagamento statusPg) {
        return repository.findByStatusPagamento(statusPg);
    }

    @Override
    public List<Pix> findAll() {
        return repository.listAll();
    }
}
