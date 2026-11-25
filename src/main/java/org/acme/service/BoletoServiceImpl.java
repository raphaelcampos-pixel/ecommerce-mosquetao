package org.acme.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.acme.model.Boleto;
import org.acme.model.StatusPagamento;
import org.acme.repository.BoletoRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped 
public class BoletoServiceImpl implements BoletoService{
    
    @Inject 
    BoletoRepository repository;

    @Override
    @Transactional 
    public Boleto create(Boleto boleto) {
        repository.persist(boleto);
        return boleto;
    }

    @Override
    @Transactional 
    public void update(Long id, Boleto boleto) {
        Boleto boletoNovo = repository.findById(id);
        if(boletoNovo == null)
            throw new RuntimeException("O boleto nao pode ser atualizado.\nTente a pesquisa outra vez para 'atualizar'.");
        boletoNovo.setCodigoPg(boleto.getCodigoPg());
        boletoNovo.setCodigoBarras(boleto.getCodigoBarras());
        boletoNovo.setValor(boleto.getValor());
        boletoNovo.setData(boleto.getData());
        boletoNovo.setStatusPg(boleto.getStatusPg());
    }

    @Override
    public void delete(Long id) {
        if(!repository.deleteById(id))
            throw new NotFoundException("O boleto nao pode ser deletado.\nTente a pesquisa outra vez para 'deletar'.");
    }

    @Override
    public Boleto findById(Long id) {
        Boleto boleto = repository.findById(id);
        if(boleto == null)
            throw new NotFoundException("O boleto nao pode ser encontrado.\nTente a pesquisa outra vez para buscar o 'id'.");
        return boleto;
    }

    @Override
    public List<Boleto> findByCodigo(String codigo) {
        return repository.findByCodigo(codigo);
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
    public List<Boleto> findByDataPg(LocalDateTime dataPg) {
        return repository.findByDataPg(dataPg);
    }

    @Override
    public List<Boleto> findByStatusPg(StatusPagamento statusPg) {
        return repository.findByStatusPagamento(statusPg);
    }

    @Override
    public List<Boleto> findAll() {
        return repository.listAll();
    }
}
