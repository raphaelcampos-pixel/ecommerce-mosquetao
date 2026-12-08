package org.acme.repository;

import java.math.BigDecimal;
import java.util.List;

import org.acme.model.Pedido;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class PedidoRepository implements PanacheRepository<Pedido> {

    public Pedido findByIdComBloqueio(Long id) {
        // Bloqueia a linha do pedido antes de carregar itens e pagamentos.
        Long bloqueado = (Long) getEntityManager()
                .createNativeQuery("select id from pedido where id = :id for no key update", Long.class)
                .setParameter("id", id)
                .getSingleResultOrNull();
        return bloqueado == null ? null : findById(bloqueado);
    }

    public boolean existsByCodigoPed(String codigo, Long excluido) {
        return excluido == null ? count("codigoPed", codigo) > 0
                : count("codigoPed = ?1 and id <> ?2", codigo, excluido) > 0;
    }

    public List<Pedido> findByCodigoPed(String codigoPed) {
        return find("upper(codigoPed) LIKE upper(?1)", "%" + codigoPed + "%").list();
    }

    public List<Pedido> findByQtdTotal(Integer qtdTotal) {
        return find("qtdTotal = ?1", qtdTotal).list();
    }

    public List<Pedido> findByPrecoTotal(BigDecimal precoTotal) {
        return find("precoTotal = ?1", precoTotal).list();
    }

    public List<Pedido> findByFrete(Double frete) {
        return find("frete = ?1", frete).list();
    }

    public List<Pedido> findByPorcentagemFrete(Integer porcentagemFrete) {
        return find("porcentagemFrete = ?1", porcentagemFrete).list();
    }

    public List<Pedido> findByUsuarioId(Long usuarioId) {
        return find("usuario.id = ?1 order by id desc", usuarioId).list();
    }

    public List<Pedido> findByEnderecoId(Long enderecoId) {
        return find("endereco.id = ?1", enderecoId).list();
    }

    public boolean existsByUsuarioId(Long usuarioId) {
        return count("usuario.id = ?1", usuarioId) > 0;
    }

    public boolean existsByEnderecoId(Long enderecoId) {
        return count("endereco.id = ?1", enderecoId) > 0;
    }
}
