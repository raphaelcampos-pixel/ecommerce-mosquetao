package org.acme.resource;

import static org.acme.resource.ResourceTestSupport.ServiceStub;
import static org.acme.resource.ResourceTestSupport.assertEmptyList;
import static org.acme.resource.ResourceTestSupport.assertListResponse;
import static org.acme.resource.ResourceTestSupport.assertServiceFailure;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.math.BigDecimal;
import java.util.List;

import org.acme.dto.BoletoDTO;
import org.acme.dto.BoletoResponseDTO;
import org.acme.dto.PagamentoResponseDTO;
import org.acme.model.Boleto;
import org.acme.model.StatusPagamento;
import org.acme.service.PagamentoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PagamentoResourceTest {

    private final ServiceStub stub = new ServiceStub();
    private final PagamentoResource resource = new PagamentoResource();
    private final Boleto boleto = boleto();

    @BeforeEach
    void setUp() {
        resource.service = stub.as(PagamentoService.class);
    }

    @Test
    void shouldReturnMappedResultsForEveryReadEndpoint() {
        stub.returns("findAll", List.of(boleto))
                .returns("listarPorPedido", List.of(boleto))
                .returns("buscarPorId", boleto)
                .returns("findByStatus", List.of(boleto))
                .returns("findByCodigoPg", List.of(boleto))
                .returns("findByValor", List.of(boleto))
                .returns("findByData", List.of(boleto));

        assertListResponse(resource.listar(), 1);
        assertListResponse(resource.buscarPorPedido(1L), 1);
        assertListResponse(resource.buscarPorStatus(StatusPagamento.PENDENTE), 1);
        assertListResponse(resource.buscarPorCodigo("BOL-1"), 1);
        assertListResponse(resource.buscarPorValor(BigDecimal.TEN), 1);
        assertListResponse(resource.buscarPorData(boleto.getData()), 1);

        var byId = resource.buscarPorId(1L);
        assertEquals(200, byId.getStatus());
        assertEquals("BOL-1",
                assertInstanceOf(PagamentoResponseDTO.class, byId.getEntity()).codigoPg());
    }

    @Test
    void shouldReturnEmptyListsWhenThereAreNoPayments() {
        assertEmptyList(resource.listar());
        assertEmptyList(resource.buscarPorPedido(1L));
    }

    @Test
    void shouldRegisterBoletoAttempt() {
        stub.returns("registrarTentativa", boleto);
        BoletoDTO dto = new BoletoDTO("12345678901", "BOL-1", BigDecimal.TEN, null);

        var response = resource.registrarBoleto(1L, dto);

        assertEquals(201, response.getStatus());
        assertEquals("BOL-1",
                assertInstanceOf(BoletoResponseDTO.class, response.getEntity()).codigoPg());
        assertEquals(1L, stub.argumentsFor("registrarTentativa")[0]);
        assertInstanceOf(Boleto.class, stub.argumentsFor("registrarTentativa")[1]);
    }

    @Test
    void shouldUpdatePaymentStatus() {
        stub.returns("atualizarStatus", boleto);

        var response = resource.atualizarStatus(1L, StatusPagamento.APROVADO);

        assertEquals(200, response.getStatus());
        assertEquals(1L, stub.argumentsFor("atualizarStatus")[0]);
        assertEquals(StatusPagamento.APROVADO, stub.argumentsFor("atualizarStatus")[1]);
    }

    @Test
    void shouldPropagateFailuresFromService() {
        var notFound = new jakarta.ws.rs.NotFoundException("not found");
        stub.fails("buscarPorId", notFound);
        assertServiceFailure(() -> resource.buscarPorId(99L), notFound);

        var failure = new IllegalStateException("failure");
        stub.fails("registrarTentativa", failure);
        assertServiceFailure(
                () -> resource.registrarBoleto(1L,
                        new BoletoDTO("123", "BOL-1", BigDecimal.TEN, null)),
                failure);
    }

    private static Boleto boleto() {
        Boleto boleto = new Boleto();
        boleto.setId(1L);
        boleto.setCodigoPg("BOL-1");
        boleto.setCodigoBarras("12345678901");
        boleto.setValor(BigDecimal.TEN);
        boleto.setData(java.time.LocalDateTime.now());
        boleto.setStatusPg(StatusPagamento.PENDENTE);
        return boleto;
    }
}
