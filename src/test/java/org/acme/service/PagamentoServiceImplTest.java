package org.acme.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.acme.exception.BusinessValidationException;
import org.acme.model.Boleto;
import org.acme.model.Cartao;
import org.acme.model.Pagamento;
import org.acme.model.Pedido;
import org.acme.model.StatusPagamento;
import org.acme.repository.PagamentoRepository;
import org.acme.repository.PedidoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.ws.rs.NotFoundException;

class PagamentoServiceImplTest {

    private PagamentoServiceImpl service;
    private FakePedidoRepository pedidoRepository;
    private FakePagamentoRepository pagamentoRepository;
    private Pedido pedido;

    @BeforeEach
    void setUp() {
        service = new PagamentoServiceImpl();
        pedidoRepository = new FakePedidoRepository();
        pagamentoRepository = new FakePagamentoRepository();
        service.pedidoRepository = pedidoRepository;
        service.pagamentoRepository = pagamentoRepository;

        pedido = new Pedido();
        pedido.setId(1L);
        pedidoRepository.add(pedido);
    }

    @Test
    void shouldRegisterPaymentAttemptAsPending() {
        Boleto boleto = boleto("BOL-1", "12345678901");

        Boleto result = service.registrarTentativa(1L, boleto);

        assertSame(boleto, result);
        assertEquals(StatusPagamento.PENDENTE, boleto.getStatusPg());
        assertNotNull(boleto.getData());
        assertSame(pedido, boleto.getPedido());
        assertTrue(pedido.getPagamentos().contains(boleto));
        assertSame(boleto, pagamentoRepository.findById(boleto.getId()));
    }

    @Test
    void shouldGenerateCodeWhenAttemptHasNoCode() {
        Cartao cartao = new Cartao();
        cartao.setMarca("Visa");
        cartao.setQtdParcelas(2);
        cartao.setValor(BigDecimal.TEN);

        Cartao result = service.registrarTentativa(1L, cartao);

        assertNotNull(result.getCodigoPg());
        assertTrue(pedido.getPagamentos().contains(result));
    }

    @Test
    void shouldThrowNotFoundWhenOrderDoesNotExist() {
        assertThrows(NotFoundException.class,
                () -> service.registrarTentativa(99L, boleto("BOL-1", "123")));
    }

    @Test
    void shouldRejectAttemptWhenOrderAlreadyHasApprovedPayment() {
        Cartao aprovado = new Cartao();
        aprovado.setStatusPg(StatusPagamento.APROVADO);
        pedido.adicionarPagamento(aprovado);

        BusinessValidationException exception = assertThrows(BusinessValidationException.class,
                () -> service.registrarTentativa(1L, boleto("BOL-1", "123")));

        assertEquals(409, exception.getStatus().getStatusCode());
    }

    @Test
    void shouldRejectDuplicatedPaymentCode() {
        pagamentoRepository.add(boleto("BOL-1", "123"));

        BusinessValidationException exception = assertThrows(BusinessValidationException.class,
                () -> service.registrarTentativa(1L, boleto("BOL-1", "456")));

        assertEquals(409, exception.getStatus().getStatusCode());
    }

    @Test
    void shouldApprovePaymentAndExpireOtherPendingAttempts() {
        Boleto aprovado = service.registrarTentativa(1L, boleto("BOL-1", "123"));
        Boleto pendente = service.registrarTentativa(1L, boleto("BOL-2", "456"));

        Pagamento result = service.atualizarStatus(aprovado.getId(), StatusPagamento.APROVADO);

        assertEquals(StatusPagamento.APROVADO, result.getStatusPg());
        assertEquals(StatusPagamento.VENCIDO, pendente.getStatusPg());
    }

    @Test
    void shouldRejectChangingApprovedPayment() {
        Boleto aprovado = boleto("BOL-1", "123");
        aprovado.setStatusPg(StatusPagamento.APROVADO);
        pagamentoRepository.add(aprovado);

        BusinessValidationException exception = assertThrows(BusinessValidationException.class,
                () -> service.atualizarStatus(aprovado.getId(), StatusPagamento.NEGADO));

        assertEquals(409, exception.getStatus().getStatusCode());
    }

    @Test
    void shouldRejectApprovingWhenAnotherPaymentIsAlreadyApproved() {
        Boleto aprovado = boleto("BOL-1", "123");
        aprovado.setStatusPg(StatusPagamento.APROVADO);
        pedido.adicionarPagamento(aprovado);

        Boleto pendente = boleto("BOL-2", "456");
        pendente.setStatusPg(StatusPagamento.PENDENTE);
        pedido.adicionarPagamento(pendente);
        pagamentoRepository.add(pendente);

        BusinessValidationException exception = assertThrows(BusinessValidationException.class,
                () -> service.atualizarStatus(pendente.getId(), StatusPagamento.APROVADO));

        assertEquals(409, exception.getStatus().getStatusCode());
    }

    @Test
    void shouldListAttemptsByOrderAndRejectUnknownOrder() {
        Boleto boleto = boleto("BOL-1", "123");
        pagamentoRepository.add(boleto);
        pagamentoRepository.byPedido = List.of(boleto);

        assertEquals(List.of(boleto), service.listarPorPedido(1L));
        assertThrows(NotFoundException.class, () -> service.listarPorPedido(99L));
    }

    private static Boleto boleto(String codigoPg, String codigoBarras) {
        Boleto boleto = new Boleto();
        boleto.setCodigoPg(codigoPg);
        boleto.setCodigoBarras(codigoBarras);
        boleto.setValor(BigDecimal.TEN);
        boleto.setData(LocalDateTime.now());
        return boleto;
    }

    private static final class FakePedidoRepository extends PedidoRepository {
        private final Map<Long, Pedido> pedidos = new LinkedHashMap<>();

        void add(Pedido pedido) {
            pedidos.put(pedido.getId(), pedido);
        }

        @Override
        public Pedido findById(Long id) {
            return pedidos.get(id);
        }
    }

    private static final class FakePagamentoRepository extends PagamentoRepository {
        private final Map<Long, Pagamento> pagamentos = new LinkedHashMap<>();
        private List<Pagamento> byPedido = new ArrayList<>();
        private long nextId = 1L;

        void add(Pagamento pagamento) {
            Long id = pagamento.getId() == null ? nextId++ : pagamento.getId();
            pagamento.setId(id);
            pagamentos.put(id, pagamento);
        }

        @Override
        public void persist(Pagamento entity) {
            add(entity);
        }

        @Override
        public Pagamento findById(Long id) {
            return pagamentos.get(id);
        }

        @Override
        public boolean existsByCodigoPg(String codigoPg) {
            return pagamentos.values().stream()
                    .anyMatch(pagamento -> codigoPg.equals(pagamento.getCodigoPg()));
        }

        @Override
        public List<Pagamento> findByPedido(Long pedidoId) {
            return byPedido;
        }

        @Override
        public Optional<Pagamento> findAprovadoByPedido(Long pedidoId) {
            return byPedido.stream()
                    .filter(pagamento -> pagamento.getStatusPg() == StatusPagamento.APROVADO)
                    .findFirst();
        }
    }
}
