package org.acme.repository;

import java.util.List;
import org.acme.model.Mosquetao;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class MosquetaoRepository implements PanacheRepository<Mosquetao> {
    public List<Mosquetao> findByNome(String nome) {
        return find("upper(nome) LIKE upper(?1) ", "%" + nome + "%").list();
    }
}
