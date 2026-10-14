package org.acme.repository;

import java.util.List;

import org.acme.model.Norma;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped 
public class NormaRepository implements PanacheRepository<Norma> {
     public List<Norma> findByCodigo(String codigo) {
        return find("upper(norma.codigo) LIKE upper(?1) ", "%" + codigo + "%").list();
    }
}
