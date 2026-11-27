package org.acme.service;

import java.util.HashSet;
import java.util.List;

import org.acme.exception.BusinessValidationException;
import org.acme.exception.ViolationDetail;
import org.acme.model.Endereco;
import org.acme.model.Perfil;
import org.acme.model.Usuario;
import org.acme.repository.PedidoRepository;
import org.acme.repository.UsuarioRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class UsuarioServiceImpl implements UsuarioService {

    @Inject
    UsuarioRepository repository;

    @Inject
    PedidoRepository pedidoRepository;

    @Override
    @Transactional
    public Usuario create(Usuario usuario) {
        repository.persist(usuario);
        return usuario;
    }

    @Override
    @Transactional
    public void update(Long id, Usuario usuario) {
        Usuario usuarioNovo = findById(id);

        usuarioNovo.setLogin(usuario.getLogin());
        usuarioNovo.setSenha(usuario.getSenha());
        usuarioNovo.setNome(usuario.getNome());
        usuarioNovo.setCpf(usuario.getCpf());
        usuarioNovo.setEmail(usuario.getEmail());

        if (usuario.getPerfis() != null) {
            usuarioNovo.setPerfis(new HashSet<>(usuario.getPerfis()));
        }

        if (usuario.getEnderecos() != null) {
            usuarioNovo.getEnderecos().clear();
            for (Endereco endereco : usuario.getEnderecos()) {
                usuarioNovo.adicionarEndereco(endereco);
            }
        }
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (pedidoRepository.existsByUsuarioId(id)) {
            throw new BusinessValidationException(
                    Response.Status.CONFLICT,
                    "O usuario nao pode ser removido.",
                    List.of(new ViolationDetail(
                            "usuario",
                            "Existem pedidos vinculados a este usuario.")));
        }

        if (!repository.deleteById(id)) {
            throw new NotFoundException("Usuario nao encontrado para o id " + id + ".");
        }
    }

    @Override
    public Usuario findById(Long id) {
        Usuario usuario = repository.findById(id);
        if (usuario == null) {
            throw new NotFoundException("Usuario nao encontrado para o id " + id + ".");
        }
        return usuario;
    }

    @Override
    public List<Usuario> findByLogin(String login) {
        return repository.findByLogin(login);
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
    public List<Usuario> findByPerfil(Perfil perfil) {
        return repository.findByPerfil(perfil);
    }

    @Override
    public List<Usuario> findAll() {
        return repository.listAll();
    }
}
