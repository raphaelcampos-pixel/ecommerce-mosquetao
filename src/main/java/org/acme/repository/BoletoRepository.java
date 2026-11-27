package org.acme.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.acme.model.Boleto;
import org.acme.model.StatusPagamento;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class BoletoRepository implements PanacheRepository<Boleto> {

    public List<Boleto> findByCodigoPg(String codigoPg) {
        return find("upper(codigoPg) LIKE upper(?1)", "%" + codigoPg + "%").list();
    }

    public List<Boleto> findByCodigoBarras(String codigoBarras) {
        return find("upper(codigoBarras) LIKE upper(?1)", "%" + codigoBarras + "%").list();
    }

    public List<Boleto> findByValor(BigDecimal valor) {
        return find("valor = ?1", valor).list();
    }

    public List<Boleto> findByData(LocalDateTime data) {
        return find("data = ?1", data).list();
    }

    public List<Boleto> findByStatusPagamento(StatusPagamento statusPg) {
        return find("statusPg = ?1", statusPg).list();
    }

    public List<Boleto> findByPedido(Long pedidoId) {
        return find("pedido.id = ?1", pedidoId).list();
    }
}
