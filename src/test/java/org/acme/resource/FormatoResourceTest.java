package org.acme.resource;

import static org.acme.resource.ResourceTestSupport.*;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.List;

import org.acme.dto.FormatoDTO;
import org.acme.dto.FormatoResponseDTO;
import org.acme.model.Formato;
import org.acme.service.FormatoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FormatoResourceTest {

    private final ServiceStub stub = new ServiceStub();
    private final FormatoResource resource = new FormatoResource();
    private final Formato formato = formato("Formato A");

    @BeforeEach
    void setUp() {
        resource.service = stub.as(FormatoService.class);
    }

    @Test
    void shouldReturnMappedResultsForEveryReadEndpoint() {
        stub.returns("findAll", List.of(formato))
                .returns("findByNome", List.of(formato))
                .returns("findByGeometria", List.of(formato))
                .returns("findByCargaDeRuptura", List.of(formato))
                .returns("findByPrazoDeValidade", List.of(formato))
                .returns("findByPeso", List.of(formato))
                .returns("findByPreco", List.of(formato))
                .returns("findById", formato);

        assertListResponse(resource.listar(), 1);
        assertListResponse(resource.buscarPorNome("Formato A"), 1);
        assertListResponse(resource.buscarPorGeometria("oval"), 1);
        assertListResponse(resource.buscarPorCargaDeRuptura(100L), 1);
        assertListResponse(resource.buscarPorPrazoDeValidade(10L), 1);
        assertListResponse(resource.buscarPorPeso(2.0), 1);
        assertListResponse(resource.buscarPorPreco(new BigDecimal("20.00")), 1);
        ResponseAssertions.assertFormato(resource.buscarPorId(1L), "Formato A");
    }

    @Test
    void shouldReturnEmptyListsWhenSearchesHaveNoMatches() {
        assertEmptyList(resource.listar());
        assertEmptyList(resource.buscarPorNome("inexistente"));
        assertEmptyList(resource.buscarPorGeometria("inexistente"));
        assertEmptyList(resource.buscarPorCargaDeRuptura(999L));
        assertEmptyList(resource.buscarPorPrazoDeValidade(999L));
        assertEmptyList(resource.buscarPorPeso(999.0));
        assertEmptyList(resource.buscarPorPreco(new BigDecimal("999.00")));
    }

    @Test
    void shouldCreateUpdateAndDeleteFormato() {
        FormatoDTO dto = new FormatoDTO("Formato B", "D", 200L, 20L, 3.0, new BigDecimal("30.00"));

        var created = resource.inserir(dto);
        assertEquals(201, created.getStatus());
        assertInstanceOf(FormatoResponseDTO.class, created.getEntity());
        assertCapturedEntity(stub, "create", Formato.class);
        Formato createdEntity = (Formato) stub.argumentsFor("create")[0];
        assertEquals("Formato B", createdEntity.getNome());
        assertEquals("D", createdEntity.getGeometria());
        assertEquals(200L, createdEntity.getCargaRuptura());
        assertEquals(20L, createdEntity.getPrazoDeValidade());
        assertEquals(3.0, createdEntity.getPeso());
        assertEquals(new BigDecimal("30.00"), createdEntity.getPreco());

        assertEquals(204, resource.atualizar(4L, dto).getStatus());
        assertEquals(4L, stub.argumentsFor("update")[0]);
        assertEquals("Formato B", ((Formato) stub.argumentsFor("update")[1]).getNome());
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
        assertServiceFailure(() -> resource.inserir(new FormatoDTO("X", "X", 1L, 1L, 1.0, BigDecimal.ONE)),
                createFailure);

        var updateFailure = new IllegalStateException("update failed");
        stub.fails("update", updateFailure);
        assertServiceFailure(() -> resource.atualizar(99L,
                new FormatoDTO("X", "X", 1L, 1L, 1.0, BigDecimal.ONE)), updateFailure);

        var deleteFailure = new jakarta.ws.rs.NotFoundException("delete failed");
        stub.fails("delete", deleteFailure);
        assertServiceFailure(() -> resource.deletar(99L), deleteFailure);
    }

    private static Formato formato(String nome) {
        Formato formato = new Formato();
        formato.setNome(nome);
        formato.setGeometria("oval");
        formato.setCargaRuptura(100L);
        formato.setPrazoDeValidade(10L);
        formato.setPeso(2.0);
        formato.setPreco(new BigDecimal("20.00"));
        return formato;
    }

    private static final class ResponseAssertions {
        private static void assertFormato(jakarta.ws.rs.core.Response response, String expectedName) {
            assertEquals(200, response.getStatus());
            FormatoResponseDTO dto = assertInstanceOf(FormatoResponseDTO.class, response.getEntity());
            assertEquals(expectedName, dto.nome());
        }
    }
}
