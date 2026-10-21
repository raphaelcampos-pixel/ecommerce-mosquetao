package org.acme.resource;

import static org.acme.resource.ResourceTestSupport.*;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.List;

import org.acme.dto.GatilhoDTO;
import org.acme.dto.GatilhoResponseDTO;
import org.acme.model.Gatilho;
import org.acme.service.GatilhoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GatilhoResourceTest {

    private final ServiceStub stub = new ServiceStub();
    private final GatilhoResource resource = new GatilhoResource();
    private final Gatilho gatilho = gatilho("Gatilho A");

    @BeforeEach
    void setUp() {
        resource.service = stub.as(GatilhoService.class);
    }

    @Test
    void shouldReturnMappedResultsForEveryReadEndpoint() {
        stub.returns("findAll", List.of(gatilho))
                .returns("findByNome", List.of(gatilho))
                .returns("findByEspessuraGatilho", List.of(gatilho))
                .returns("findByTipoAbertura", List.of(gatilho))
                .returns("findByCargaDeRuptura", List.of(gatilho))
                .returns("findByPrazoDeValidade", List.of(gatilho))
                .returns("findByPeso", List.of(gatilho))
                .returns("findByPreco", List.of(gatilho))
                .returns("findById", gatilho);

        assertListResponse(resource.listar(), 1);
        assertListResponse(resource.buscarPorNome("Gatilho A"), 1);
        assertListResponse(resource.buscarPorEspessuraGatilho(1.5), 1);
        assertListResponse(resource.buscarPorTipoAbertura("Rosca"), 1);
        assertListResponse(resource.buscarPorCargaDeRuptura(100L), 1);
        assertListResponse(resource.buscarPorPrazoDeValidade(10L), 1);
        assertListResponse(resource.buscarPorPeso(2.0), 1);
        assertListResponse(resource.buscarPorPreco(new BigDecimal("20.00")), 1);
        var byId = resource.buscarPorId(1L);
        assertEquals(200, byId.getStatus());
        assertEquals("Gatilho A", assertInstanceOf(GatilhoResponseDTO.class, byId.getEntity()).nome());
    }

    @Test
    void shouldReturnEmptyListsWhenSearchesHaveNoMatches() {
        assertEmptyList(resource.listar());
        assertEmptyList(resource.buscarPorNome("inexistente"));
        assertEmptyList(resource.buscarPorEspessuraGatilho(999.0));
        assertEmptyList(resource.buscarPorTipoAbertura("inexistente"));
        assertEmptyList(resource.buscarPorCargaDeRuptura(999L));
        assertEmptyList(resource.buscarPorPrazoDeValidade(999L));
        assertEmptyList(resource.buscarPorPeso(999.0));
        assertEmptyList(resource.buscarPorPreco(new BigDecimal("999.00")));
    }

    @Test
    void shouldCreateUpdateAndDeleteGatilho() {
        GatilhoDTO dto = new GatilhoDTO("Gatilho B", 2.5, "Trava", 200L, 20L, 3.0, new BigDecimal("30.00"));

        var created = resource.inserir(dto);
        assertEquals(201, created.getStatus());
        assertInstanceOf(GatilhoResponseDTO.class, created.getEntity());
        assertCapturedEntity(stub, "create", Gatilho.class);
        assertGatilho((Gatilho) stub.argumentsFor("create")[0], dto);

        assertEquals(204, resource.atualizar(4L, dto).getStatus());
        assertEquals(4L, stub.argumentsFor("update")[0]);
        assertGatilho((Gatilho) stub.argumentsFor("update")[1], dto);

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

    private static GatilhoDTO dto() {
        return new GatilhoDTO("Gatilho B", 2.5, "Trava", 200L, 20L, 3.0, new BigDecimal("30.00"));
    }

    private static void assertGatilho(Gatilho actual, GatilhoDTO expected) {
        assertEquals(expected.nome(), actual.getNome());
        assertEquals(expected.espessuraGatilho(), actual.getEspessuraGatilho());
        assertEquals(expected.tipoAbertura(), actual.getTipoAbertura());
        assertEquals(expected.cargaDeRuptura(), actual.getCargaRuptura());
        assertEquals(expected.prazoDeValidade(), actual.getPrazoDeValidade());
        assertEquals(expected.peso(), actual.getPeso());
        assertEquals(expected.preco(), actual.getPreco());
    }

    private static Gatilho gatilho(String nome) {
        Gatilho gatilho = new Gatilho();
        gatilho.setNome(nome);
        gatilho.setEspessuraGatilho(1.5);
        gatilho.setTipoAbertura("Rosca");
        gatilho.setCargaRuptura(100L);
        gatilho.setPrazoDeValidade(10L);
        gatilho.setPeso(2.0);
        gatilho.setPreco(new BigDecimal("20.00"));
        return gatilho;
    }
}
