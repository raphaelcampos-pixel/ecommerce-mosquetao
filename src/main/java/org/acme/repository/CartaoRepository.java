package org.acme.repository;

import java.util.List;

import org.acme.model.Cartao;
import org.acme.model.StatusPagamento;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class CartaoRepository implements PanacheRepository<Cartao> {

    public List<Cartao> findByMarca(String marca) {
        return find("upper(marca) LIKE upper(?1)", "%" + marca + "%").list();
    }

    public List<Cartao> findByQtdParcelas(Integer qtdParcelas) {
        return find("qtdParcelas = ?1", qtdParcelas).list();
    }

    public List<Cartao> findByStatusPagamento(StatusPagamento statusPg) {
        return find("statusPg = ?1", statusPg).list();
    }

    public List<Cartao> findByPedido(Long pedidoId) {
        return find("pedido.id = ?1", pedidoId).list();
    }
}
