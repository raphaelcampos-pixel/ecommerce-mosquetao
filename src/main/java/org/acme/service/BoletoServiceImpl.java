package org.acme.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.acme.exception.BusinessValidationException;
import org.acme.exception.ViolationDetail;
import org.acme.model.Boleto;
import org.acme.model.StatusPagamento;
import org.acme.repository.BoletoRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class BoletoServiceImpl implements BoletoService {

    @Inject
    BoletoRepository repository;

    @Override
    @Transactional
    public void update(Long id, Boleto boleto) {
        Boleto boletoNovo = findById(id);
        boletoNovo.setCodigoBarras(boleto.getCodigoBarras());
        boletoNovo.setValor(boleto.getValor());

        if (boleto.getCodigoPg() != null) {
            boletoNovo.setCodigoPg(boleto.getCodigoPg());
        }
        if (boleto.getData() != null) {
            boletoNovo.setData(boleto.getData());
        }
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Boleto boleto = findById(id);
        if (boleto.getStatusPg() == StatusPagamento.APROVADO) {
            throw new BusinessValidationException(
                    Response.Status.CONFLICT,
                    "Pagamento aprovado nao pode ser removido.",
                    List.of(new ViolationDetail("pagamento", "Pagamento aprovado e imutavel.")));
        }
        repository.delete(boleto);
    }

    @Override
    public Boleto findById(Long id) {
        Boleto boleto = repository.findById(id);
        if (boleto == null) {
            throw new NotFoundException("Boleto nao encontrado para o id " + id + ".");
        }
        return boleto;
    }

    @Override
    public List<Boleto> findByCodigoPg(String codigoPg) {
        return repository.findByCodigoPg(codigoPg);
    }

    @Override
    public List<Boleto> findByCodigoBarras(String codigoBarras) {
        return repository.findByCodigoBarras(codigoBarras);
    }

    @Override
    public List<Boleto> findByValor(BigDecimal valor) {
        return repository.findByValor(valor);
    }

    @Override
    public List<Boleto> findByData(LocalDateTime data) {
        return repository.findByData(data);
    }

    @Override
    public List<Boleto> findByStatusPg(StatusPagamento statusPg) {
        return repository.findByStatusPagamento(statusPg);
    }

    @Override
    public List<Boleto> findByPedido(Long pedidoId) {
        return repository.findByPedido(pedidoId);
    }

    @Override
    public List<Boleto> findAll() {
        return repository.listAll();
    }
}
