package org.acme.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

import org.acme.dto.PerfilClienteDTO;
import org.acme.exception.BusinessValidationException;
import org.acme.exception.ViolationDetail;
import org.acme.model.Endereco;
import org.acme.model.Perfil;
import org.acme.model.Usuario;
import org.acme.repository.PedidoRepository;
import org.acme.repository.UsuarioRepository;
import org.hibernate.exception.ConstraintViolationException;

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
        validarIdentidade(usuario.getLogin(), usuario.getEmail(), usuario.getCpf(), null);
        usuario.setLogin(normalizarLogin(usuario.getLogin()));
        usuario.setEmail(normalizarEmail(usuario.getEmail()));
        usuario.setSenha(Senhas.gerarHash(usuario.getSenha()));
        if (usuario.getEnderecos() == null) {
            usuario.setEnderecos(new ArrayList<>());
        }
        gravar(() -> repository.persistAndFlush(usuario));
        return usuario;
    }

    @Override
    @Transactional
    public void update(Long id, Usuario usuario) {
        Usuario usuarioNovo = findById(id);
        validarIdentidade(usuario.getLogin(), usuario.getEmail(), usuario.getCpf(), id);

        usuarioNovo.setLogin(normalizarLogin(usuario.getLogin()));
        usuarioNovo.setSenha(Senhas.gerarHash(usuario.getSenha()));
        usuarioNovo.limparRecuperacaoSenha();
        usuarioNovo.setNome(usuario.getNome());
        usuarioNovo.setCpf(usuario.getCpf());
        usuarioNovo.setEmail(normalizarEmail(usuario.getEmail()));

        if (usuario.getPerfis() != null) {
            usuarioNovo.setPerfis(new HashSet<>(usuario.getPerfis()));
        }

        if (usuario.getEnderecos() != null) {
            if (pedidoRepository.existsByUsuarioId(id)) {
                throw new BusinessValidationException(Response.Status.CONFLICT,
                        "Edite os enderecos individualmente para preservar os pedidos.", List.of());
            }
            usuarioNovo.getEnderecos().clear();
            for (Endereco endereco : usuario.getEnderecos()) {
                usuarioNovo.adicionarEndereco(endereco);
            }
        }
        gravar(repository::flush);
    }

    @Override
    @Transactional
    public Usuario editarPerfil(Long id, PerfilClienteDTO dto) {
        Usuario usuario = findById(id);
        String login = normalizarLogin(dto.login());
        if (!login.equals(usuario.getLogin())) {
            exigirLoginCliente(login);
        }
        validarIdentidade(dto.login(), dto.email(), usuario.getCpf(), id);
        String email = normalizarEmail(dto.email());
        if (!email.equals(usuario.getEmail())) {
            usuario.limparRecuperacaoSenha();
        }
        usuario.setLogin(login);
        usuario.setNome(dto.nome().strip());
        usuario.setEmail(email);
        gravar(repository::flush);
        return usuario;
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

    private void validarIdentidade(String login, String email, String cpf, Long id) {
        if (repository.existeOutraConta(normalizarLogin(login), normalizarEmail(email), cpf, id)) {
            throw cadastroDuplicado();
        }
    }

    private static void gravar(Runnable operacao) {
        try {
            operacao.run();
        } catch (ConstraintViolationException e) {
            if ("23505".equals(e.getSQLException().getSQLState())) {
                throw cadastroDuplicado();
            }
            throw e;
        }
    }

    private static BusinessValidationException cadastroDuplicado() {
        return new BusinessValidationException(Response.Status.CONFLICT,
                "Login, e-mail ou CPF ja em uso.", List.of());
    }

    static String normalizarLogin(String login) {
        return login.strip().toLowerCase(Locale.ROOT);
    }

    static void exigirLoginCliente(String loginNormalizado) {
        if ("admin".equals(loginNormalizado)) {
            throw new BusinessValidationException(Response.Status.CONFLICT, "O login não está disponível.",
                    List.of(new ViolationDetail("login", "Escolha outro login.")));
        }
    }

    static String normalizarEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
