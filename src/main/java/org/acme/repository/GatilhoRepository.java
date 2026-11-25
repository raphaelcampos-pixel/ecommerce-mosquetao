package org.acme.repository;

import java.math.BigDecimal;
import java.util.List;

import org.acme.model.Gatilho;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class GatilhoRepository implements PanacheRepository<Gatilho> {
    public List<Gatilho> findByNome(String nome) {
        return find("upper(nome) LIKE upper(?1)", "%" + nome + "%").list();
    }

    public List<Gatilho> findByEspessuraGatilho(Double espessuraGatilho) {
        return find("upper(espessuraGatilho) LIKE upper(?1)", "%" + espessuraGatilho + "%").list();
    }

    public List<Gatilho> findByTipoAbertura(String tipoAbertura) {
        return find("upper(tipoAbertura) LIKE upper(?1)", "%" + tipoAbertura + "%").list();
    }

    public List<Gatilho> findByCargaDeRuptura(Long cargaDeRuptura) {
        return find("upper(cargaDeRuptura) LIKE upper(?1)", "%" + cargaDeRuptura + "%").list();
    }

    public List<Gatilho> findByPrazoDeValidade(Long prazoDeValidade) {
        return find("upper(prazoDeValidade) LIKE upper(?1)", "%" + prazoDeValidade + "%").list();
    }

    public List<Gatilho> findByPeso(Double peso) {
        return find("upper(peso) LIKE upper(?1)", "%" + peso + "%").list();
    }

    public List<Gatilho> findByPreco(BigDecimal preco) {
        return find("upper(preco) LIKE upper(?1)", "%" + preco + "%").list();
    }
}
