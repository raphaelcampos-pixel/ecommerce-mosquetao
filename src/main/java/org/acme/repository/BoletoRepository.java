package org.acme.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.acme.model.Boleto;
import org.acme.model.StatusPagamento;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class BoletoRepository implements PanacheRepository<Boleto>{
    public List<Boleto> findByCodigo(String codigo){
        return find("upper(codigo) LIKE upper(?1)", "%" + codigo + "%").list();
    }

    public List<Boleto> findByCodigoBarras(String codigoBarras){
        return find("upper(codigoBarras) LIKE upper(?1)", "%" + codigoBarras + "%").list();
    }

    public List<Boleto> findByValor(BigDecimal valor){
        return find("upper(valor) LIKE upper(?1)", "%" + valor + "%").list();
    }

    public List<Boleto> findByDataPg(LocalDateTime dataPg){
        return find("upper(dataPg) LIKE upper(?1)", "%" + dataPg + "%").list();
    }

    public List<Boleto> findByStatusPagamento(StatusPagamento statusPg){
        return find("upper(statusPg) LIKE upper(?1)", "%" + statusPg + "%").list();
    }
}
