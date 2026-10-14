package org.acme.repository;

import java.math.BigDecimal;
import java.util.List;

import org.acme.model.Formato;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class FormatoRepository implements PanacheRepository<Formato> {
    public List<Formato> findByNome(String nome) {
        return find("upper(formato.nome) LIKE upper(?1)", "%" + nome + "%").list();
    }

    public List<Formato> findByGeometria(String geometria) {
        return find("upper(formato.geometria) LIKE upper(?1)", "%" + geometria + "%").list();
    }

    public List<Formato> findByCargaDeRuptura(Long cargaDeRuptura) {
        return find("upper(formato.cargaDeRuptura) LIKE upper(?1)", "%" + cargaDeRuptura + "%").list();
    }

    public List<Formato> findByPrazoDeValidade(Long prazoDeValidade) {
        return find("upper(formato.prazoDeValidade) LIKE upper(?1)", "%" + prazoDeValidade + "%").list();
    }

    public List<Formato> findByPeso(Double peso) {
        return find("upper(formato.peso) LIKE upper(?1)", "%" + peso + "%").list();
    }

    public List<Formato> findByPreco(BigDecimal preco) {
        return find("upper(formato.preco) LIKE upper(?1)", "%" + preco + "%").list();
    }
}
