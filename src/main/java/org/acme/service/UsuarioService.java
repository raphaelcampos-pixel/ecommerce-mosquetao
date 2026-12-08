package org.acme.service;

import java.util.List;

import org.acme.model.Perfil;
import org.acme.model.Usuario;
import org.acme.dto.PerfilClienteDTO;

public interface UsuarioService {

    Usuario create(Usuario usuario);

    void update(Long id, Usuario usuario);

    void delete(Long id);

    Usuario findById(Long id);
    Usuario editarPerfil(Long id, PerfilClienteDTO dto);

    List<Usuario> findByLogin(String login);

    List<Usuario> findByNome(String nome);

    List<Usuario> findByCpf(String cpf);

    List<Usuario> findByEmail(String email);

    List<Usuario> findByPerfil(Perfil perfil);

    List<Usuario> findAll();
}
