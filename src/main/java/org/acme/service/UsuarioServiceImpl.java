package org.acme.service;

import java.util.List;

import org.acme.model.Usuario;
import org.acme.repository.UsuarioRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped 
public class UsuarioServiceImpl implements UsuarioService {

    @Inject 
    UsuarioRepository repository;

    @Override
    public Usuario create(Usuario usuario) {
        repository.persist(usuario);
        return usuario;
    }

    @Override
    public void update(Long id, Usuario usuario) {
        Usuario usuarioNovo = repository.findById(id);
        if(usuario == null)
            throw new RuntimeException("O usuario nao pode ser atualizado.\nTente a pesquisa outra vez para 'atualizar'.");
        usuarioNovo.setLogin(usuario.getLogin());
        usuarioNovo.setSenha(usuario.getSenha());
        usuarioNovo.setNome(usuario.getNome());
        usuarioNovo.setCpf(usuario.getCpf());
        usuarioNovo.setEmail(usuario.getEmail());
    }

    @Override
    public void delete(Long id) {
        if(!repository.deleteById(id))
            throw new NotFoundException("O usuario nao pode ser deletado.\nTente a pesquisa outra vez para 'deletar'.");
    }

    @Override
    public Usuario findById(Long id) {
        Usuario usuario = repository.findById(id);
        if(usuario == null)
            throw new NotFoundException("O usuario nao pode ser encontrado.\nTente a pesquisa outra vez para buscar o 'id'.");
        return usuario;
    }

    @Override
    public List<Usuario> findByLogin(String login) {
        return repository.findByLogin(login);
    }

    @Override
    public List<Usuario> findBySenha(String senha) {
        return repository.findBySenha(senha);
    }

    @Override
    public List<Usuario> findByNome(String nome) {
        return repository.findByNome(nome);
    }

    @Override
    public List<Usuario> findByCpf(String cpf) {
        return repository.findByCpf(cpf);
    }

    @Override
    public List<Usuario> findByEmail(String email) {
        return repository.findByEmail(email);
    }

    @Override
    public List<Usuario> findAll() {
        return repository.listAll();
    }
    
}
