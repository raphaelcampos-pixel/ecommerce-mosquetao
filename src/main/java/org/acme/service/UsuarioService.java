package org.acme.service;

import java.util.List;

import org.acme.model.Usuario;

public interface UsuarioService {
    Usuario create (Usuario usuario);
    void update (Long id, Usuario usuario);
    void delete (Long id);
    Usuario findById(Long id);
    List<Usuario> findByLogin(String login);
    List<Usuario> findBySenha(String senha);
    List<Usuario> findByNome(String nome);
    List<Usuario> findByCpf(String cpf);
    List<Usuario> findByEmail(String email);
    List<Usuario> findAll();
}
