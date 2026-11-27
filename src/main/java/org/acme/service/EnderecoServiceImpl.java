package org.acme.service;

import java.util.List;

import org.acme.exception.BusinessValidationException;
import org.acme.exception.ViolationDetail;
import org.acme.model.Endereco;
import org.acme.model.Usuario;
import org.acme.repository.EnderecoRepository;
import org.acme.repository.PedidoRepository;
import org.acme.repository.UsuarioRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class EnderecoServiceImpl implements EnderecoService {

    @Inject
    EnderecoRepository repository;

    @Inject
    UsuarioRepository usuarioRepository;

    @Inject
    PedidoRepository pedidoRepository;

    @Override
    @Transactional
    public Endereco create(Endereco endereco) {
        endereco.setUsuario(resolverUsuario(endereco));
        repository.persist(endereco);
        return endereco;
    }

    @Override
    @Transactional
    public Endereco update(Long id, Endereco endereco) {
        Endereco enderecoNovo = findById(id);
        enderecoNovo.setCep(endereco.getCep());
        enderecoNovo.setLogradouro(endereco.getLogradouro());
        enderecoNovo.setComplemento(endereco.getComplemento());
        enderecoNovo.setUnidade(endereco.getUnidade());
        enderecoNovo.setBairro(endereco.getBairro());

        if (endereco.getUsuario() != null && endereco.getUsuario().getId() != null) {
            enderecoNovo.setUsuario(resolverUsuario(endereco));
        }

        return enderecoNovo;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Endereco endereco = findById(id);

        if (pedidoRepository.existsByEnderecoId(id)) {
            throw new BusinessValidationException(
                    Response.Status.CONFLICT,
                    "O endereco nao pode ser removido.",
                    List.of(new ViolationDetail(
                            "endereco",
                            "Existem pedidos vinculados a este endereco.")));
        }

        repository.delete(endereco);
    }

    @Override
    public Endereco findById(Long id) {
        Endereco endereco = repository.findById(id);
        if (endereco == null) {
            throw new NotFoundException("Endereco nao encontrado para o id " + id + ".");
        }
        return endereco;
    }

    @Override
    public List<Endereco> findByUsuarioId(Long usuarioId) {
        if (usuarioRepository.findById(usuarioId) == null) {
            throw new NotFoundException("Usuario nao encontrado para o id " + usuarioId + ".");
        }
        return repository.findByUsuarioId(usuarioId);
    }

    @Override
    public List<Endereco> findAll() {
        return repository.listAll();
    }

    private Usuario resolverUsuario(Endereco endereco) {
        if (endereco.getUsuario() == null || endereco.getUsuario().getId() == null) {
            throw new BusinessValidationException(
                    Response.Status.BAD_REQUEST,
                    "O usuario do endereco deve ser informado.",
                    List.of(new ViolationDetail("usuarioId", "Usuario nao informado.")));
        }

        Usuario usuario = usuarioRepository.findById(endereco.getUsuario().getId());
        if (usuario == null) {
            throw new NotFoundException("Usuario nao encontrado para o id " + endereco.getUsuario().getId() + ".");
        }
        return usuario;
    }
}
