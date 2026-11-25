package org.acme.repository;

import java.math.BigDecimal;
import java.util.List;

import org.acme.model.TravaSeguranca;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TravaSegurancaRepository implements PanacheRepository<TravaSeguranca> {
    public List<TravaSeguranca> findByNome(String nome) {
        return find("upper(nome) LIKE upper(?1)", "%" + nome + "%").list();
    }

    public List<TravaSeguranca> findByNumeroPassos(Integer numeroPassos) {
        return find("upper(numeroPassos) LIKE upper(?1)", "%" + numeroPassos + "%").list();
    }

    public List<TravaSeguranca> findByCargaDeRuptura(Long cargaDeRuptura) {
        return find("upper(cargaDeRuptura) LIKE upper(?1)", "%" + cargaDeRuptura + "%").list();
    }

    public List<TravaSeguranca> findByPrazoDeValidade(Long prazoDeValidade) {
        return find("upper(prazoDeValidade) LIKE upper(?1)", "%" + prazoDeValidade + "%").list();
    }

    public List<TravaSeguranca> findByPeso(Double peso) {
        return find("upper(peso) LIKE upper(?1)", "%" + peso + "%").list();
    }

    public List<TravaSeguranca> findByPreco(BigDecimal preco) {
        return find("upper(preco) LIKE upper(?1)", "%" + preco + "%").list();
    }
}
