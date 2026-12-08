package org.acme.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.acme.exception.BusinessValidationException;
import org.acme.exception.ViolationDetail;
import org.acme.model.Endereco;
import org.acme.model.ItemPedido;
import org.acme.model.Mosquetao;
import org.acme.model.Pedido;
import org.acme.model.Usuario;
import org.acme.repository.EnderecoRepository;
import org.acme.repository.MosquetaoRepository;
import org.acme.repository.PedidoRepository;
import org.acme.repository.UsuarioRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class PedidoServiceImpl implements PedidoService {

    @Inject
    PedidoRepository repository;

    @Inject
    UsuarioRepository usuarioRepository;

    @Inject
    EnderecoRepository enderecoRepository;

    @Inject
    MosquetaoRepository mosquetaoRepository;

    @Override
    @Transactional
    public Pedido create(Pedido pedido) {
        validarCodigo(pedido.getCodigoPed(), null);
        resolverReferencias(pedido);
        pedido.recalcularTotais();
        pedido.setDataCriacao(LocalDateTime.now());
        repository.persist(pedido);
        return pedido;
    }

    @Override
    @Transactional
    public void update(Long id, Pedido pedido) {
        Pedido pedidoNovo = buscarBloqueado(id);
        exigirEditavel(pedidoNovo);
        validarCodigo(pedido.getCodigoPed(), id);
        resolverReferencias(pedido);

        pedidoNovo.setCodigoPed(pedido.getCodigoPed());
        pedidoNovo.setFrete(pedido.getFrete());
        pedidoNovo.setPorcentagemFrete(pedido.getPorcentagemFrete());
        pedidoNovo.setUsuario(pedido.getUsuario());
        pedidoNovo.setEndereco(pedido.getEndereco());

        pedidoNovo.getItens().clear();
        for (ItemPedido item : pedido.getItens()) {
            pedidoNovo.adicionarItem(item);
        }

        pedidoNovo.recalcularTotais();
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Pedido pedido = buscarBloqueado(id);
        exigirEditavel(pedido);
        repository.delete(pedido);
    }

    @Override
    public Pedido findById(Long id) {
        Pedido pedido = repository.findById(id);
        if (pedido == null) {
            throw new NotFoundException("Pedido nao encontrado para o id " + id + ".");
        }
        return pedido;
    }

    @Override
    public List<Pedido> findByCodigoPed(String codigo) {
        return repository.findByCodigoPed(codigo);
    }

    @Override
    public List<Pedido> findByQtdTotal(Integer qtdTotal) {
        return repository.findByQtdTotal(qtdTotal);
    }

    @Override
    public List<Pedido> findByPrecoTotal(BigDecimal precoTotal) {
        return repository.findByPrecoTotal(precoTotal);
    }

    @Override
    public List<Pedido> findByFrete(Double frete) {
        return repository.findByFrete(frete);
    }

    @Override
    public List<Pedido> findByPorcentagemFrete(Integer porcentagemFrete) {
        return repository.findByPorcentagemFrete(porcentagemFrete);
    }

    @Override
    public List<Pedido> findByUsuarioId(Long usuarioId) {
        return repository.findByUsuarioId(usuarioId);
    }

    @Override
    public List<Pedido> findByEnderecoId(Long enderecoId) {
        return repository.findByEnderecoId(enderecoId);
    }

    @Override
    public List<Pedido> findAll() {
        return repository.listAll();
    }

    private void resolverReferencias(Pedido pedido) {
        if (pedido.getUsuario() == null || pedido.getUsuario().getId() == null) {
            throw new BusinessValidationException(
                    Response.Status.BAD_REQUEST,
                    "O usuario do pedido deve ser informado.",
                    List.of(new ViolationDetail("usuarioId", "Usuario nao informado.")));
        }

        Usuario usuario = usuarioRepository.findById(pedido.getUsuario().getId());
        if (usuario == null) {
            throw new NotFoundException(
                    "Usuario nao encontrado para o id " + pedido.getUsuario().getId() + ".");
        }

        if (pedido.getEndereco() == null || pedido.getEndereco().getId() == null) {
            throw new BusinessValidationException(
                    Response.Status.BAD_REQUEST,
                    "O endereco de entrega deve ser informado.",
                    List.of(new ViolationDetail("enderecoId", "Endereco nao informado.")));
        }

        Endereco endereco = enderecoRepository.findById(pedido.getEndereco().getId());
        if (endereco == null) {
            throw new NotFoundException(
                    "Endereco nao encontrado para o id " + pedido.getEndereco().getId() + ".");
        }

        if (endereco.getUsuario() == null || !usuario.getId().equals(endereco.getUsuario().getId())) {
            throw new BusinessValidationException(
                    Response.Status.BAD_REQUEST,
                    "O endereco informado nao pertence ao usuario do pedido.",
                    List.of(new ViolationDetail(
                            "enderecoId",
                            "O endereco de entrega deve pertencer ao usuario.")));
        }

        pedido.setUsuario(usuario);
        pedido.setEndereco(endereco);

        if (pedido.getItens() == null || pedido.getItens().isEmpty()) {
            throw new BusinessValidationException(
                    Response.Status.BAD_REQUEST,
                    "O pedido deve ter ao menos um item.",
                    List.of(new ViolationDetail("itens", "Nenhum item informado.")));
        }

        for (ItemPedido item : pedido.getItens()) {
            if (item.getMosquetao() == null || item.getMosquetao().getId() == null) {
                throw new BusinessValidationException(
                        Response.Status.BAD_REQUEST,
                        "O mosquetao do item deve ser informado.",
                        List.of(new ViolationDetail("mosquetaoId", "Mosquetao nao informado.")));
            }

            Mosquetao mosquetao = mosquetaoRepository.findById(item.getMosquetao().getId());
            if (mosquetao == null) {
                throw new NotFoundException(
                        "Mosquetao nao encontrado para o id " + item.getMosquetao().getId() + ".");
            }

            item.setMosquetao(mosquetao);
            item.setPrecoUnit(mosquetao.getPreco());
            item.setPedido(pedido);
        }
    }

    private Pedido buscarBloqueado(Long id) {
        Pedido pedido = repository.findByIdComBloqueio(id);
        if (pedido == null) {
            throw new NotFoundException("Pedido nao encontrado para o id " + id + ".");
        }
        return pedido;
    }

    static void exigirEditavel(Pedido pedido) {
        if (pedido.possuiPagamentoAprovado()) {
            throw new BusinessValidationException(Response.Status.CONFLICT,
                    "Pedido ja pago nao pode ser alterado ou removido.", List.of());
        }
    }

    private void validarCodigo(String codigo, Long id) {
        if (repository.existsByCodigoPed(codigo, id)) {
            throw new BusinessValidationException(Response.Status.CONFLICT, "O codigo do pedido ja esta em uso.",
                    List.of(new ViolationDetail("codigoPed", "O codigo do pedido deve ser unico.")));
        }
    }
}
