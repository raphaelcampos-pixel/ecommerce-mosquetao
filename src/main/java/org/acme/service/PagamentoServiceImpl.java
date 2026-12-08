package org.acme.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.acme.exception.BusinessValidationException;
import org.acme.exception.ViolationDetail;
import org.acme.model.Pagamento;
import org.acme.model.Pedido;
import org.acme.model.StatusPagamento;
import org.acme.repository.PagamentoRepository;
import org.acme.repository.PedidoRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class PagamentoServiceImpl implements PagamentoService {

    @Inject
    PedidoRepository pedidoRepository;

    @Inject
    PagamentoRepository pagamentoRepository;

    @Override
    @Transactional
    public <T extends Pagamento> T registrarTentativa(Long pedidoId, T pagamento) {
        if (pagamento == null) {
            throw new BusinessValidationException(
                    Response.Status.BAD_REQUEST,
                    "O pagamento deve ser informado.",
                    List.of(new ViolationDetail("pagamento", "Pagamento nao informado.")));
        }

        Pedido pedido = pedidoRepository.findByIdComBloqueio(pedidoId);
        if (pedido == null) {
            throw new NotFoundException("Pedido nao encontrado para o id " + pedidoId + ".");
        }

        if (pedido.possuiPagamentoAprovado()) {
            throw new BusinessValidationException(
                    Response.Status.CONFLICT,
                    "O pedido ja possui pagamento aprovado.",
                    List.of(new ViolationDetail(
                            "pagamento",
                            "Nao e permitido registrar nova tentativa para um pedido ja pago.")));
        }

        if (pedido.getPrecoTotal() == null || pedido.getPrecoTotal().signum() <= 0) {
            throw conflito("O pedido precisa ter um total positivo para receber pagamento.");
        }
        pagamento.setValor(pedido.getPrecoTotal());
        pagamento.setStatusPg(StatusPagamento.PENDENTE);
        pagamento.setData(LocalDateTime.now());

        if (pagamento.getCodigoPg() == null || pagamento.getCodigoPg().isBlank()) {
            pagamento.setCodigoPg(UUID.randomUUID().toString());
        }

        if (pagamentoRepository.existsByCodigoPg(pagamento.getCodigoPg())) {
            throw new BusinessValidationException(
                    Response.Status.CONFLICT,
                    "Ja existe um pagamento com o codigo informado.",
                    List.of(new ViolationDetail(
                            "codigoPg",
                            "O codigo do pagamento deve ser unico.")));
        }

        pedido.adicionarPagamento(pagamento);
        pagamentoRepository.persist(pagamento);

        return pagamento;
    }

    @Override
    public List<Pagamento> listarPorPedido(Long pedidoId) {
        if (pedidoRepository.findById(pedidoId) == null) {
            throw new NotFoundException("Pedido nao encontrado para o id " + pedidoId + ".");
        }
        return pagamentoRepository.findByPedido(pedidoId);
    }

    @Override
    public Pagamento buscarPorId(Long id) {
        Pagamento pagamento = pagamentoRepository.findById(id);
        if (pagamento == null) {
            throw new NotFoundException("Pagamento nao encontrado para o id " + id + ".");
        }
        return pagamento;
    }

    @Override
    @Transactional
    public Pagamento atualizarStatus(Long pagamentoId, StatusPagamento novoStatus) {
        if (novoStatus == null) {
            throw new BusinessValidationException(
                    Response.Status.BAD_REQUEST,
                    "O novo status deve ser informado.",
                    List.of(new ViolationDetail("statusPg", "Status nao informado.")));
        }

        Pagamento pagamento = buscarComPedidoBloqueado(pagamentoId, Pagamento.class);
        Pedido pedido = pagamento.getPedido();
        exigirPendente(pagamento);

        if (novoStatus == StatusPagamento.APROVADO) {
            if (pedido.possuiPagamentoAprovado()) {
                throw conflito("O pedido ja possui outro pagamento aprovado.");
            }
            if (pagamento.getValor().compareTo(pedido.getPrecoTotal()) != 0) {
                throw conflito("O total do pedido mudou. Registre uma nova tentativa de pagamento.");
            }
        }

        pagamento.setStatusPg(novoStatus);

        if (novoStatus == StatusPagamento.APROVADO) {
            pedido.getPagamentos().stream()
                    .filter(outro -> outro != pagamento)
                    .filter(outro -> outro.getStatusPg() == StatusPagamento.PENDENTE)
                    .forEach(outro -> outro.setStatusPg(StatusPagamento.VENCIDO));
        }

        return pagamento;
    }

    @Override
    @Transactional(Transactional.TxType.MANDATORY)
    public <T extends Pagamento> T buscarPendenteParaEdicao(Long id, Class<T> tipo) {
        T pagamento = buscarComPedidoBloqueado(id, tipo);
        exigirPendente(pagamento);
        return pagamento;
    }

    @Override
    @Transactional
    public void removerTentativa(Long id, Class<? extends Pagamento> tipo) {
        Pagamento pagamento = buscarComPedidoBloqueado(id, tipo);
        if (pagamento.getStatusPg() == StatusPagamento.APROVADO) {
            throw conflito("Pagamento aprovado nao pode ser removido.");
        }
        pagamento.getPedido().removerPagamento(pagamento);
        pagamentoRepository.delete(pagamento);
    }

    private <T extends Pagamento> T buscarComPedidoBloqueado(Long id, Class<T> tipo) {
        Long pedidoId = pagamentoRepository.findPedidoId(id);
        Pedido pedido = pedidoId == null ? null : pedidoRepository.findByIdComBloqueio(pedidoId);
        if (pedido == null) {
            throw pagamentoNaoEncontrado(id);
        }
        return pedido.getPagamentos().stream()
                .filter(pagamento -> id.equals(pagamento.getId()) && tipo.isInstance(pagamento))
                .map(tipo::cast)
                .findFirst()
                .orElseThrow(() -> pagamentoNaoEncontrado(id));
    }

    private static void exigirPendente(Pagamento pagamento) {
        if (pagamento.getStatusPg() != StatusPagamento.PENDENTE) {
            throw conflito("Somente pagamentos pendentes podem ser alterados.");
        }
    }

    private static BusinessValidationException conflito(String mensagem) {
        return new BusinessValidationException(Response.Status.CONFLICT, mensagem,
                List.of(new ViolationDetail("pagamento", mensagem)));
    }

    private static NotFoundException pagamentoNaoEncontrado(Long id) {
        return new NotFoundException("Pagamento nao encontrado para o id " + id + ".");
    }

    @Override
    public List<Pagamento> findByStatus(StatusPagamento statusPg) {
        return pagamentoRepository.findByStatus(statusPg);
    }

    @Override
    public List<Pagamento> findByCodigoPg(String codigoPg) {
        return pagamentoRepository.findByCodigoPg(codigoPg);
    }

    @Override
    public List<Pagamento> findByValor(BigDecimal valor) {
        return pagamentoRepository.findByValor(valor);
    }

    @Override
    public List<Pagamento> findByData(LocalDateTime data) {
        return pagamentoRepository.findByData(data);
    }

    @Override
    public List<Pagamento> findAll() {
        return pagamentoRepository.listAll();
    }
}
