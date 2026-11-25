package org.acme.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.acme.model.Pedido;
import org.acme.model.StatusPagamento;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped 
public class PedidoRepository implements PanacheRepository<Pedido> {

    public List<Pedido> findByCodigoPed(String codigoPed){
        return find("upper(codigoPed) LIKE upper(?1)", "%" + codigoPed + "%").list();
    }

    public List<Pedido> findByQtdTotal(Integer qtdTotal){
        return find("upper(qtdTotal) LIKE upper(?1)", "%" + qtdTotal + "%").list();
    }

    public List<Pedido> findByPrecoTotal(BigDecimal precoTotal){
        return find("upper(precoTotal) LIKE upper(?1)", "%" + precoTotal + "%").list();
    }

    public List<Pedido> findByFrete(Double frete){
        return find("upper(frete) LIKE upper(?!)", "%" + frete + "%").list();
    }

    public List<Pedido> findByPorcentagemFrete(Integer porcentagemFrete){
        return find("upper(porcentagemFrete) LIKE upper(?1)", "%" + porcentagemFrete + "%").list();
    }

    public List<Pedido> findByCodigoPg(String codigoPg){
        return find("upper(codigoPg) LIKE upper(?1)", "%" + codigoPg + "%").list();
    }

    public List<Pedido> findByValor(BigDecimal valor){
        return find("upper(valor) LIKE upper(?1)","%" + valor + "%").list();
    }

    public List<Pedido> findByData(LocalDateTime data){
        return find("upper(data) LIKE upper(?1)", "%" + data + "%").list();
    }

    public List<Pedido> findByStatusPagamento(StatusPagamento statusPg){
        return find("upper(statusPg) LIKE upper(?1)", "%" + statusPg + "%").list();
    }
}
