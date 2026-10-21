package org.acme.resource;

import static org.acme.resource.ResourceTestSupport.*;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.List;

import org.acme.dto.TravaSegurancaDTO;
import org.acme.dto.TravaSegurancaResponseDTO;
import org.acme.model.TravaSeguranca;
import org.acme.service.TravaSegurancaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TravaSegurancaResourceTest {

    private final ServiceStub stub = new ServiceStub();
    private final TravaSegurancaResource resource = new TravaSegurancaResource();
    private final TravaSeguranca trava = trava("Trava A");

    @BeforeEach
    void setUp() {
        resource.service = stub.as(TravaSegurancaService.class);
    }

    @Test
    void shouldReturnMappedResultsForEveryReadEndpoint() {
        stub.returns("findAll", List.of(trava))
                .returns("findByNome", List.of(trava))
                .returns("findByNumeroPassos", List.of(trava))
                .returns("findByCargaDeRuptura", List.of(trava))
                .returns("findByPrazoDeValidade", List.of(trava))
                .returns("findByPeso", List.of(trava))
                .returns("findByPreco", List.of(trava))
                .returns("findById", trava);

        assertListResponse(resource.listar(), 1);
        assertListResponse(resource.buscarPorNome("Trava A"), 1);
        assertListResponse(resource.buscarPorNumeroPassos(2), 1);
        assertListResponse(resource.buscarPorCargaDeRuptura(100L), 1);
        assertListResponse(resource.buscarPorPrazoDeValidade(10L), 1);
        assertListResponse(resource.buscarPorPeso(2.0), 1);
        assertListResponse(resource.buscarPorPreco(new BigDecimal("20.00")), 1);
        var byId = resource.buscarPorId(1L);
        assertEquals(200, byId.getStatus());
        assertEquals("Trava A", assertInstanceOf(TravaSegurancaResponseDTO.class, byId.getEntity()).nome());
    }

    @Test
    void shouldReturnEmptyListsWhenSearchesHaveNoMatches() {
        assertEmptyList(resource.listar());
        assertEmptyList(resource.buscarPorNome("inexistente"));
        assertEmptyList(resource.buscarPorNumeroPassos(999));
        assertEmptyList(resource.buscarPorCargaDeRuptura(999L));
        assertEmptyList(resource.buscarPorPrazoDeValidade(999L));
        assertEmptyList(resource.buscarPorPeso(999.0));
        assertEmptyList(resource.buscarPorPreco(new BigDecimal("999.00")));
    }

    @Test
    void shouldCreateUpdateAndDeleteTravaSeguranca() {
        TravaSegurancaDTO dto = new TravaSegurancaDTO("Trava B", 3, 200L, 20L, 3.0, new BigDecimal("30.00"));

        var created = resource.inserir(dto);
        assertEquals(201, created.getStatus());
        assertInstanceOf(TravaSegurancaResponseDTO.class, created.getEntity());
        assertCapturedEntity(stub, "create", TravaSeguranca.class);
        assertTrava((TravaSeguranca) stub.argumentsFor("create")[0], dto);

        assertEquals(204, resource.atualizar(4L, dto).getStatus());
        assertEquals(4L, stub.argumentsFor("update")[0]);
        assertTrava((TravaSeguranca) stub.argumentsFor("update")[1], dto);

        assertDoesNotThrow(() -> resource.deletar(4L));
        assertEquals(4L, stub.argumentsFor("delete")[0]);
    }

    @Test
    void shouldPropagateFailuresFromService() {
        var notFound = new jakarta.ws.rs.NotFoundException("not found");
        stub.fails("findById", notFound);
        assertServiceFailure(() -> resource.buscarPorId(99L), notFound);

        var createFailure = new IllegalStateException("create failed");
        stub.fails("create", createFailure);
        assertServiceFailure(() -> resource.inserir(dto()), createFailure);

        var updateFailure = new IllegalStateException("update failed");
        stub.fails("update", updateFailure);
        assertServiceFailure(() -> resource.atualizar(99L, dto()), updateFailure);

        var deleteFailure = new jakarta.ws.rs.NotFoundException("delete failed");
        stub.fails("delete", deleteFailure);
        assertServiceFailure(() -> resource.deletar(99L), deleteFailure);
    }

    private static TravaSegurancaDTO dto() {
        return new TravaSegurancaDTO("Trava B", 3, 200L, 20L, 3.0, new BigDecimal("30.00"));
    }

    private static void assertTrava(TravaSeguranca actual, TravaSegurancaDTO expected) {
        assertEquals(expected.nome(), actual.getNome());
        assertEquals(expected.numeroPassos(), actual.getNumeroPassos());
        assertEquals(expected.cargaDeRuptura(), actual.getCargaRuptura());
        assertEquals(expected.prazoDeValidade(), actual.getPrazoDeValidade());
        assertEquals(expected.peso(), actual.getPeso());
        assertEquals(expected.preco(), actual.getPreco());
    }

    private static TravaSeguranca trava(String nome) {
        TravaSeguranca trava = new TravaSeguranca();
        trava.setNome(nome);
        trava.setNumeroPassos(2);
        trava.setCargaRuptura(100L);
        trava.setPrazoDeValidade(10L);
        trava.setPeso(2.0);
        trava.setPreco(new BigDecimal("20.00"));
        return trava;
    }
}
