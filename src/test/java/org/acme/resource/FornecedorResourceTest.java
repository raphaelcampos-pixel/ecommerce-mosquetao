package org.acme.resource;

import static org.acme.resource.ResourceTestSupport.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.acme.dto.FornecedorDTO;
import org.acme.dto.FornecedorResponseDTO;
import org.acme.model.Fornecedor;
import org.acme.service.FornecedorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FornecedorResourceTest {

    private final ServiceStub stub = new ServiceStub();
    private final FornecedorResource resource = new FornecedorResource();
    private final Fornecedor fornecedor = fornecedor("Fornecedor A");

    @BeforeEach
    void setUp() {
        resource.service = stub.as(FornecedorService.class);
    }

    @Test
    void shouldReturnMappedResultsForEveryReadEndpoint() {
        stub.returns("findAll", List.of(fornecedor))
                .returns("findByNome", List.of(fornecedor))
                .returns("findByCnpj", List.of(fornecedor))
                .returns("findByTelefone", List.of(fornecedor))
                .returns("findById", fornecedor);

        assertListResponse(resource.listar(), 1);
        assertListResponse(resource.buscarPorNome("Fornecedor A"), 1);
        assertListResponse(resource.buscarPorCnpj("12345678000199"), 1);
        assertListResponse(resource.buscarPorTelefone("11999999999"), 1);
        var byId = resource.buscarPorId(1L);
        assertEquals(200, byId.getStatus());
        assertEquals("Fornecedor A", assertInstanceOf(FornecedorResponseDTO.class, byId.getEntity()).nome());
    }

    @Test
    void shouldReturnEmptyListsWhenSearchesHaveNoMatches() {
        assertEmptyList(resource.listar());
        assertEmptyList(resource.buscarPorNome("inexistente"));
        assertEmptyList(resource.buscarPorCnpj("00000000000000"));
        assertEmptyList(resource.buscarPorTelefone("00000000000"));
    }

    @Test
    void shouldCreateUpdateAndDeleteFornecedorWithAllDtoFields() {
        FornecedorDTO dto = new FornecedorDTO("Fornecedor B", "12345678000199", "11999999999");

        var created = resource.inserir(dto);
        assertEquals(201, created.getStatus());
        assertInstanceOf(FornecedorResponseDTO.class, created.getEntity());
        assertCapturedEntity(stub, "create", Fornecedor.class);
        Fornecedor createdEntity = (Fornecedor) stub.argumentsFor("create")[0];
        assertEquals("Fornecedor B", createdEntity.getNome());
        assertEquals("12345678000199", createdEntity.getCnpj());
        assertEquals("11999999999", createdEntity.getTelefone());

        assertEquals(204, resource.atualizar(4L, dto).getStatus());
        assertEquals(4L, stub.argumentsFor("update")[0]);
        Fornecedor updated = (Fornecedor) stub.argumentsFor("update")[1];
        assertEquals(dto.cnpj(), updated.getCnpj());
        assertEquals(dto.telefone(), updated.getTelefone());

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
        assertServiceFailure(() -> resource.inserir(new FornecedorDTO("AB", "12345678000199", "11999999999")),
                createFailure);

        var updateFailure = new IllegalStateException("update failed");
        stub.fails("update", updateFailure);
        assertServiceFailure(() -> resource.atualizar(99L,
                new FornecedorDTO("AB", "12345678000199", "11999999999")), updateFailure);

        var deleteFailure = new jakarta.ws.rs.NotFoundException("delete failed");
        stub.fails("delete", deleteFailure);
        assertServiceFailure(() -> resource.deletar(99L), deleteFailure);
    }

    private static Fornecedor fornecedor(String nome) {
        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setNome(nome);
        fornecedor.setCnpj("12345678000199");
        fornecedor.setTelefone("11999999999");
        return fornecedor;
    }
}
