package org.acme.repository;

import java.util.List;

import org.acme.model.Marca;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class MarcaRepository implements PanacheRepository<Marca> {
    public List<Marca> findByNomeMarca(String nomeMarca) {
        return find("upper(marca.nome) LIKE upper(?1)", "%" + nomeMarca + "%").list();
    }
}
