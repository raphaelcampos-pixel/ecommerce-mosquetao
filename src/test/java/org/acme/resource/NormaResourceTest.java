package org.acme.resource;

import static org.acme.resource.ResourceTestSupport.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.acme.dto.NormaDTO;
import org.acme.dto.NormaResponseDTO;
import org.acme.model.Norma;
import org.acme.service.NormaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class NormaResourceTest {

    private final ServiceStub stub = new ServiceStub();
    private final NormaResource resource = new NormaResource();
    private final Norma norma = norma("UIAA 123");

    @BeforeEach
    void setUp() {
        resource.service = stub.as(NormaService.class);
    }

    @Test
    void shouldReturnMappedResultsForEveryReadEndpoint() {
        stub.returns("findAll", List.of(norma))
                .returns("findByCodigo", List.of(norma))
                .returns("findById", norma);

        assertListResponse(resource.listar(), 1);
        assertListResponse(resource.buscarPorCodigo("UIAA 123"), 1);
        var byId = resource.buscarPorId(1L);
        assertEquals(200, byId.getStatus());
        assertEquals("UIAA 123", assertInstanceOf(NormaResponseDTO.class, byId.getEntity()).codigo());
    }

    @Test
    void shouldReturnEmptyListsWhenSearchesHaveNoMatches() {
        assertEmptyList(resource.listar());
        assertEmptyList(resource.buscarPorCodigo("inexistente"));
    }

    @Test
    void shouldCreateUpdateAndDeleteNorma() {
        NormaDTO dto = new NormaDTO("UIAA 456");

        var created = resource.inserir(dto);
        assertEquals(201, created.getStatus());
        assertInstanceOf(NormaResponseDTO.class, created.getEntity());
        assertCapturedEntity(stub, "create", Norma.class);
        assertEquals("UIAA 456", ((Norma) stub.argumentsFor("create")[0]).getCodigo());

        assertEquals(204, resource.atualizar(4L, dto).getStatus());
        assertEquals(4L, stub.argumentsFor("update")[0]);
        assertEquals("UIAA 456", ((Norma) stub.argumentsFor("update")[1]).getCodigo());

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
        assertServiceFailure(() -> resource.inserir(new NormaDTO("AB")), createFailure);

        var updateFailure = new IllegalStateException("update failed");
        stub.fails("update", updateFailure);
        assertServiceFailure(() -> resource.atualizar(99L, new NormaDTO("AB")), updateFailure);

        var deleteFailure = new jakarta.ws.rs.NotFoundException("delete failed");
        stub.fails("delete", deleteFailure);
        assertServiceFailure(() -> resource.deletar(99L), deleteFailure);
    }

    private static Norma norma(String codigo) {
        Norma norma = new Norma();
        norma.setCodigo(codigo);
        return norma;
    }
}
