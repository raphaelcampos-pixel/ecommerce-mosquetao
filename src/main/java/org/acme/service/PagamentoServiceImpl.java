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

        Pedido pedido = pedidoRepository.findById(pedidoId);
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

        Pagamento pagamento = buscarPorId(pagamentoId);

        if (pagamento.getStatusPg() == StatusPagamento.APROVADO) {
            throw new BusinessValidationException(
                    Response.Status.CONFLICT,
                    "Pagamento ja aprovado nao pode ser alterado.",
                    List.of(new ViolationDetail("statusPg", "Pagamento aprovado e imutavel.")));
        }

        if (novoStatus == StatusPagamento.APROVADO) {
            if (pagamento.getPedido() == null) {
                throw new BusinessValidationException(
                        Response.Status.BAD_REQUEST,
                        "O pagamento deve estar vinculado a um pedido.",
                        List.of(new ViolationDetail(
                                "pedido",
                                "Nao e possivel aprovar um pagamento sem pedido.")));
            }

            if (pagamento.getPedido().possuiPagamentoAprovado()) {
                throw new BusinessValidationException(
                        Response.Status.CONFLICT,
                        "O pedido ja possui outro pagamento aprovado.",
                        List.of(new ViolationDetail(
                                "statusPg",
                                "So pode existir um pagamento aprovado por pedido.")));
            }
        }

        pagamento.setStatusPg(novoStatus);

        if (novoStatus == StatusPagamento.APROVADO) {
            pagamento.getPedido().getPagamentos().stream()
                    .filter(outro -> outro != pagamento)
                    .filter(outro -> outro.getStatusPg() == StatusPagamento.PENDENTE)
                    .forEach(outro -> outro.setStatusPg(StatusPagamento.VENCIDO));
        }

        return pagamento;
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
