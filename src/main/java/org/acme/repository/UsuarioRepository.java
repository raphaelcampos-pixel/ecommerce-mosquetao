package org.acme.repository;

import java.util.List;
import java.util.Optional;

import org.acme.model.Perfil;
import org.acme.model.Usuario;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.LockModeType;

@ApplicationScoped
public class UsuarioRepository implements PanacheRepository<Usuario> {

    public Usuario findByIdComBloqueio(Long id) {
        Long bloqueado = (Long) getEntityManager()
                .createNativeQuery("select id from usuario where id = :id for no key update", Long.class)
                .setParameter("id", id)
                .getSingleResultOrNull();
        return bloqueado == null ? null : findById(bloqueado);
    }

    public Optional<Usuario> findByLoginExato(String login) {
        return find("lower(login) = ?1", login).singleResultOptional();
    }

    public boolean existeOutraConta(String login, String email, String cpf, Long id) {
        String identidade = "(lower(login) = ?1 or lower(email) = ?2 or cpf = ?3)";
        return id == null ? count(identidade, login, email, cpf) > 0
                : count(identidade + " and id <> ?4", login, email, cpf, id) > 0;
    }

    public Optional<Usuario> findByEmailComBloqueio(String email) {
        return find("lower(email) = ?1", email).withLock(LockModeType.PESSIMISTIC_WRITE).singleResultOptional();
    }

    public Optional<Usuario> findByRecuperacaoSenhaComBloqueio(String hash) {
        return find("recuperacaoSenhaHash", hash).withLock(LockModeType.PESSIMISTIC_WRITE).singleResultOptional();
    }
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
