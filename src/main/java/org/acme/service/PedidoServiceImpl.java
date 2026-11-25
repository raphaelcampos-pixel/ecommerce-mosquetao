package org.acme.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.acme.model.Pedido;
import org.acme.model.StatusPagamento;
import org.acme.repository.PedidoRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped 
public class PedidoServiceImpl implements PedidoService{

    @Inject 
    PedidoRepository repository;

    @Override
    @Transactional 
    public Pedido create(Pedido pedido) {
        repository.persist(pedido);
        return pedido;
    }

    @Override
    public void update(Long id, Pedido pedido) {
        Pedido pedidoNovo = repository.findById(id);
        if(pedidoNovo == null)
            throw new RuntimeException("O pedido nao pode ser atualizado.\nTente a pesquisa outra vez para 'atualizar'.");
        
        pedidoNovo.setCodigoPed(pedido.getCodigoPed());
        pedidoNovo.setQtdTotal(pedido.getQtdTotal());
        pedidoNovo.setPrecoTotal(pedido.getPrecoTotal());
        pedidoNovo.setFrete(pedido.getFrete());
        pedidoNovo.setPorcentagemFrete(pedido.getPorcentagemFrete());
    }

    @Override
    public void delete(Long id) {
        if(!repository.deleteById(id))
            throw new NotFoundException("O pedido nao pode ser deletado.\nTente a pesquisa outra vez para 'deletar'.");
    }

    @Override
    public Pedido findById(Long id) {
        Pedido pedido = repository.findById(id);
        if(pedido == null)
            throw new NotFoundException("O pedido nao pode ser encontrado.\nTente a pesquisa novamente para buscar o 'id'.");
        return pedido;
    }

    @Override
    public List<Pedido> findByCodigoPed(String codigoPed) {
        return repository.findByCodigoPed(codigoPed);
    }

    @Override
    public List<Pedido> findByQtdTotal(Integer qtdTotal) {
        return repository.findByQtdTotal(qtdTotal);
    }

    @Override
    public List<Pedido> findByPrecoTotal(BigDecimal precoTotal) {
        return repository.findByPrecoTotal(precoTotal);
    }

    @Override
    public List<Pedido> findByFrete(Double frete) {
        return repository.findByFrete(frete);
    }

    @Override
    public List<Pedido> findByPorcentagemFrete(Integer porcentagemFrete) {
        return repository.findByPorcentagemFrete(porcentagemFrete);
    }

    @Override
    public List<Pedido> findAll() {
        return repository.listAll();
    }

    @Override
    public List<Pedido> findByCodigoPg(String codigoPg) {
        return repository.findByCodigoPg(codigoPg);
    }

    @Override
    public List<Pedido> findByValor(BigDecimal valor) {
        return repository.findByValor(valor);
    }

    @Override
    public List<Pedido> findByData(LocalDateTime data) {
        return repository.findByData(data);
    }

    @Override
    public List<Pedido> findByStatusPg(StatusPagamento statusPg) {
        return repository.findByStatusPagamento(statusPg);
    }

    
}
