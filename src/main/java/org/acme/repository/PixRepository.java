package org.acme.repository;

import java.util.List;

import org.acme.model.Pix;
import org.acme.model.StatusPagamento;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class PixRepository implements PanacheRepository<Pix> {

    public List<Pix> findByChave(String chave) {
        return find("upper(chave) LIKE upper(?1)", "%" + chave + "%").list();
    }

    public List<Pix> findByCodigoPg(String codigoPg) {
        return find("upper(codigoPg) LIKE upper(?1)", "%" + codigoPg + "%").list();
    }

    public List<Pix> findByStatusPagamento(StatusPagamento statusPg) {
        return find("statusPg = ?1", statusPg).list();
    }

    public List<Pix> findByPedido(Long pedidoId) {
        return find("pedido.id = ?1", pedidoId).list();
    }
}
