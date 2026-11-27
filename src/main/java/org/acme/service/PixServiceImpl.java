package org.acme.service;

import java.util.List;

import org.acme.exception.BusinessValidationException;
import org.acme.exception.ViolationDetail;
import org.acme.model.Pix;
import org.acme.model.StatusPagamento;
import org.acme.repository.PixRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class PixServiceImpl implements PixService {

    @Inject
    PixRepository repository;

    @Override
    @Transactional
    public void update(Long id, Pix pix) {
        Pix pixNovo = findById(id);
        pixNovo.setChave(pix.getChave());
        pixNovo.setQrCode(pix.getQrCode());
        pixNovo.setValor(pix.getValor());

        if (pix.getCodigoPg() != null) {
            pixNovo.setCodigoPg(pix.getCodigoPg());
        }
        if (pix.getData() != null) {
            pixNovo.setData(pix.getData());
        }
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Pix pix = findById(id);
        if (pix.getStatusPg() == StatusPagamento.APROVADO) {
            throw new BusinessValidationException(
                    Response.Status.CONFLICT,
                    "Pagamento aprovado nao pode ser removido.",
                    List.of(new ViolationDetail("pagamento", "Pagamento aprovado e imutavel.")));
        }
        repository.delete(pix);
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
