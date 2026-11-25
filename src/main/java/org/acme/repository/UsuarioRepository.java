package org.acme.repository;

import java.util.List;

import org.acme.model.Usuario;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class UsuarioRepository implements PanacheRepository<Usuario> {
    public List<Usuario> findByLogin(String login) {
        return find("upper(login) LIKE upper(?1)", "%" + login + "%").list();
    }

    public List<Usuario> findBySenha(String senha) {
        return find("upper(senha) LIKE upper(?1)", "%" + senha + "%").list();
    }

    public List<Usuario> findByNome(String nome) {
        return find("upper(nome) LIKE upper(?1)", "%" + nome + "%").list();
    }

    public List<Usuario> findByCpf(String cpf) {
        return find("upper(cpf) LIKE upper(?1)", "%" + cpf + "%").list();
    }

    public List<Usuario> findByEmail(String email) {
        return find("upper(email) LIKE upper(?1)", "%" + email + "%").list();
    }
}
