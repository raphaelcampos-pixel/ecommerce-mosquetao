package org.acme.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.acme.model.Pagamento;
import org.acme.model.StatusPagamento;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class PagamentoRepository implements PanacheRepository<Pagamento> {

    public Long findPedidoId(Long pagamentoId) {
        return getEntityManager().createQuery(
                "select p.pedido.id from Pagamento p where p.id = :id", Long.class)
                .setParameter("id", pagamentoId)
                .getSingleResultOrNull();
    }

    public List<Pagamento> findByPedido(Long pedidoId) {
        return find("pedido.id = ?1 order by data desc", pedidoId).list();
    }

    public Optional<Pagamento> findAprovadoByPedido(Long pedidoId) {
        return find("pedido.id = ?1 and statusPg = ?2", pedidoId, StatusPagamento.APROVADO)
                .firstResultOptional();
    }

    public List<Pagamento> findByStatus(StatusPagamento statusPg) {
        return find("statusPg = ?1", statusPg).list();
    }

    public List<Pagamento> findByCodigoPg(String codigoPg) {
        return find("upper(codigoPg) LIKE upper(?1)", "%" + codigoPg + "%").list();
    }

    public List<Pagamento> findByValor(BigDecimal valor) {
        return find("valor = ?1", valor).list();
    }

    public List<Pagamento> findByData(LocalDateTime data) {
        return find("data = ?1", data).list();
    }

    public boolean existsByCodigoPg(String codigoPg) {
        return count("codigoPg = ?1", codigoPg) > 0;
    }
}
