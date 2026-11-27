package org.acme.repository;

import java.util.List;

import org.acme.model.Perfil;
import org.acme.model.Usuario;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class UsuarioRepository implements PanacheRepository<Usuario> {

    public List<Usuario> findByLogin(String login) {
        return find("upper(login) LIKE upper(?1)", "%" + login + "%").list();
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

    public List<Usuario> findByPerfil(Perfil perfil) {
        return find("select distinct u from Usuario u join u.perfis p where p = ?1", perfil).list();
    }
}
