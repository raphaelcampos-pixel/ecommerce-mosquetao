package org.acme.repository;

import java.util.List;

import org.acme.model.Endereco;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class EnderecoRepository implements PanacheRepository<Endereco> {

    public List<Endereco> findByUsuarioId(Long usuarioId) {
        return find("usuario.id = ?1", usuarioId).list();
    }

    public List<Endereco> findByCep(String cep) {
        return find("upper(cep) LIKE upper(?1)", "%" + cep + "%").list();
    }

    public boolean existsByUsuarioId(Long usuarioId) {
        return count("usuario.id = ?1", usuarioId) > 0;
    }
}
