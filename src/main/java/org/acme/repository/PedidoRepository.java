package org.acme.repository;

import java.math.BigDecimal;
import java.util.List;

import org.acme.model.Pedido;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class PedidoRepository implements PanacheRepository<Pedido> {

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
        return find("usuario.id = ?1", usuarioId).list();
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
