package org.acme.resource;

import static org.acme.resource.ResourceTestSupport.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.acme.dto.MarcaDTO;
import org.acme.dto.MarcaResponseDTO;
import org.acme.model.Marca;
import org.acme.service.MarcaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MarcaResourceTest {

    private final ServiceStub stub = new ServiceStub();
    private final MarcaResource resource = new MarcaResource();
    private final Marca marca = marca("Marca A");

    @BeforeEach
    void setUp() {
        resource.service = stub.as(MarcaService.class);
    }

    @Test
    void shouldReturnMappedResultsForEveryReadEndpoint() {
        stub.returns("findAll", List.of(marca))
                .returns("findByNome", List.of(marca))
                .returns("findById", marca);

        assertListResponse(resource.listar(), 1);
        assertListResponse(resource.buscarPorNome("Marca A"), 1);
        var byId = resource.buscarPorId(1L);
        assertEquals(200, byId.getStatus());
        assertEquals("Marca A", assertInstanceOf(MarcaResponseDTO.class, byId.getEntity()).nome());
    }

    @Test
    void shouldReturnEmptyListsWhenSearchesHaveNoMatches() {
        assertEmptyList(resource.listar());
        assertEmptyList(resource.buscarPorNome("inexistente"));
    }

    @Test
    void shouldCreateUpdateAndDeleteMarca() {
        MarcaDTO dto = new MarcaDTO("Marca B");

        var created = resource.inserir(dto);
        assertEquals(201, created.getStatus());
        assertInstanceOf(MarcaResponseDTO.class, created.getEntity());
        assertCapturedEntity(stub, "create", Marca.class);
        assertEquals("Marca B", ((Marca) stub.argumentsFor("create")[0]).getNome());

        assertEquals(204, resource.atualizar(4L, dto).getStatus());
        assertEquals(4L, stub.argumentsFor("update")[0]);
        assertEquals("Marca B", ((Marca) stub.argumentsFor("update")[1]).getNome());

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
        assertServiceFailure(() -> resource.inserir(new MarcaDTO("AB")), createFailure);

        var updateFailure = new IllegalStateException("update failed");
        stub.fails("update", updateFailure);
        assertServiceFailure(() -> resource.atualizar(99L, new MarcaDTO("AB")), updateFailure);

        var deleteFailure = new jakarta.ws.rs.NotFoundException("delete failed");
        stub.fails("delete", deleteFailure);
        assertServiceFailure(() -> resource.deletar(99L), deleteFailure);
    }

    private static Marca marca(String nome) {
        Marca marca = new Marca();
        marca.setNome(nome);
        return marca;
    }
}
