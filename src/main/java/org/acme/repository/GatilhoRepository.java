package org.acme.repository;

import java.math.BigDecimal;
import java.util.List;

import org.acme.model.Gatilho;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class GatilhoRepository implements PanacheRepository<Gatilho> {
    public List<Gatilho> findByNome(String nome) {
        return find("upper(gatilho.nome) LIKE upper(?1)", "%" + nome + "%").list();
    }

    public List<Gatilho> findByEspessuraGatilho(Double espessuraGatilho) {
        return find("upper(gatilho.espessuraGatilho) LIKE upper(?1)", "%" + espessuraGatilho + "%").list();
    }

    public List<Gatilho> findByTipoAbertura(String tipoAbertura) {
        return find("upper(gatilho.tipoAbertura) LIKE upper(?1)", "%" + tipoAbertura + "%").list();
    }

    public List<Gatilho> findByCargaDeRuptura(Long cargaDeRuptura) {
        return find("upper(gatilho.cargaDeRuptura) LIKE upper(?1)", "%" + cargaDeRuptura + "%").list();
    }

    public List<Gatilho> findByPrazoDeValidade(Long prazoDeValidade) {
        return find("upper(gatilho.prazoDeValidade) LIKE upper(?1)", "%" + prazoDeValidade + "%").list();
    }

    public List<Gatilho> findByPeso(Double peso) {
        return find("upper(gatilho.peso) LIKE upper(?1)", "%" + peso + "%").list();
    }

    public List<Gatilho> findByPreco(BigDecimal preco) {
        return find("upper(gatilho.preco) LIKE upper(?1)", "%" + preco + "%").list();
    }
}
