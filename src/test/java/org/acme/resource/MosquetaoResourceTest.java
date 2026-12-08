package org.acme.resource;

import java.math.BigDecimal;
import static org.acme.resource.ResourceTestSupport.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.acme.dto.FormatoDTO;
import org.acme.dto.FornecedorDTO;
import org.acme.dto.GatilhoDTO;
import org.acme.dto.MarcaDTO;
import org.acme.dto.MosquetaoDTO;
import org.acme.dto.MosquetaoResponseDTO;
import org.acme.dto.NormaDTO;
import org.acme.dto.TravaSegurancaDTO;
import org.acme.model.Formato;
import org.acme.model.Fornecedor;
import org.acme.model.Gatilho;
import org.acme.model.Marca;
import org.acme.model.Material;
import org.acme.model.Modalidade;
import org.acme.model.Mosquetao;
import org.acme.model.Norma;
import org.acme.model.TravaSeguranca;
import org.acme.service.MosquetaoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MosquetaoResourceTest {

    private final ServiceStub stub = new ServiceStub();
    private final MosquetaoResource resource = new MosquetaoResource();
    private final Mosquetao mosquetao = mosquetao();

    @BeforeEach
    void setUp() {
        resource.service = stub.as(MosquetaoService.class);
    }

    @Test
    void shouldReturnMappedResultsForEveryReadEndpoint() {
        stub.returns("findAll", List.of(mosquetao))
                .returns("findByNome", List.of(mosquetao))
                .returns("findByFormatoId", List.of(mosquetao))
                .returns("findByTravaSegurancaId", List.of(mosquetao))
                .returns("findByGatilhoId", List.of(mosquetao))
                .returns("findByMarcaId", List.of(mosquetao))
                .returns("findByNormaId", List.of(mosquetao))
                .returns("findByFornecedorId", List.of(mosquetao))
                .returns("findById", mosquetao);

        assertListResponse(resource.listar(), 1);
        assertListResponse(resource.buscarPorNome("Mosquetao A"), 1);
        assertListResponse(resource.buscarPorFormatoId(1L), 1);
        assertListResponse(resource.buscarPorTravaSegurancaId(2L), 1);
        assertListResponse(resource.buscarPorGatilhoId(3L), 1);
        assertListResponse(resource.buscarPorMarcaId(4L), 1);
        assertListResponse(resource.buscarPorNormaId(5L), 1);
        assertListResponse(resource.buscarPorFornecedorId(6L), 1);

        var byId = resource.buscarPorId(7L);
        assertEquals(200, byId.getStatus());
        MosquetaoResponseDTO response = assertInstanceOf(MosquetaoResponseDTO.class, byId.getEntity());
        assertEquals("Mosquetao A", response.nome());
        assertEquals("Formato", response.formato());
        assertEquals("Trava", response.travaSeguranca());
        assertEquals("Gatilho", response.gatilho());
        assertEquals("Marca", response.marca());
        assertEquals("Norma", response.norma());
        assertEquals("Fornecedor", response.fornecedor());
    }

    @Test
    void shouldReturnEmptyListsWhenSearchesHaveNoMatches() {
        assertEmptyList(resource.listar());
        assertEmptyList(resource.buscarPorNome("inexistente"));
        assertEmptyList(resource.buscarPorFormatoId(99L));
        assertEmptyList(resource.buscarPorTravaSegurancaId(99L));
        assertEmptyList(resource.buscarPorGatilhoId(99L));
        assertEmptyList(resource.buscarPorMarcaId(99L));
        assertEmptyList(resource.buscarPorNormaId(99L));
        assertEmptyList(resource.buscarPorFornecedorId(99L));
    }

    @Test
    void shouldCreateUpdateAndDeleteMosquetao() {
        MosquetaoDTO dto = dto();

        var created = resource.inserir(dto);
        assertEquals(201, created.getStatus());
        assertInstanceOf(MosquetaoResponseDTO.class, created.getEntity());
        assertCapturedEntity(stub, "create", Mosquetao.class);
        assertMappedMosquetao((Mosquetao) stub.argumentsFor("create")[0], dto);

        assertEquals(204, resource.atualizar(8L, dto).getStatus());
        assertEquals(8L, stub.argumentsFor("update")[0]);
        assertMappedMosquetao((Mosquetao) stub.argumentsFor("update")[1], dto);

        assertDoesNotThrow(() -> resource.deletar(8L));
        assertEquals(8L, stub.argumentsFor("delete")[0]);
    }

    @Test
    void shouldPreferRelatedIdsWhenBothFormsAreSent() {
        MosquetaoDTO dto = new MosquetaoDTO(
                "Mosq. ids",
                BigDecimal.TEN,
                new FormatoDTO("Formato", "Retangular", 100L, 12L, 2.5, BigDecimal.valueOf(50.0)),
                new TravaSegurancaDTO("Trava", 2, 100L, 12L, 1.5, BigDecimal.valueOf(20.0)),
                new GatilhoDTO("Gatilho", 1.0, "Manual", 100L, 12L, 1.0, BigDecimal.valueOf(30.0)),
                new MarcaDTO("Marca"),
                new NormaDTO("Norma"),
                new FornecedorDTO("Fornecedor", "12345678901234", "11999999999"),
                11L,
                12L,
                13L,
                14L,
                15L,
                16L,
                Material.ALUMINIO,
                Modalidade.ALPINISMO);

        resource.inserir(dto);

        Mosquetao capturado = (Mosquetao) stub.argumentsFor("create")[0];
        assertEquals(11L, capturado.getFormato().getId());
        assertEquals(12L, capturado.getTravaSeguranca().getId());
        assertEquals(13L, capturado.getGatilho().getId());
        assertEquals(14L, capturado.getMarca().getId());
        assertEquals(15L, capturado.getNorma().getId());
        assertEquals(16L, capturado.getFornecedor().getId());
        assertNull(capturado.getFormato().getNome());
        assertNull(capturado.getMarca().getNome());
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

    private static MosquetaoDTO dto() {
        return new MosquetaoDTO(
                "Mosquetao A",
                BigDecimal.valueOf(100.0),
                new FormatoDTO("Formato", "Retangular", 100L, 12L, 2.5, BigDecimal.valueOf(50.0)),
                new TravaSegurancaDTO("Trava", 2, 100L, 12L, 1.5, BigDecimal.valueOf(20.0)),
                new GatilhoDTO("Gatilho", 1.0, "Manual", 100L, 12L, 1.0, BigDecimal.valueOf(30.0)),
                new MarcaDTO("Marca"),
                new NormaDTO("Norma"),
                new FornecedorDTO("Fornecedor", "12345678901234", "11999999999"),
                null,
                null,
                null,
                null,
                null,
                null,
                Material.ALUMINIO,
                Modalidade.ALPINISMO);
    }

    private void assertMappedMosquetao(Mosquetao actual, MosquetaoDTO expected) {
        assertEquals(expected.nome(), actual.getNome());
        assertEquals(expected.preco(), actual.getPreco());
        assertEquals(expected.formato().nome(), actual.getFormato().getNome());
        assertEquals(expected.travaSeguranca().nome(), actual.getTravaSeguranca().getNome());
        assertEquals(expected.gatilho().nome(), actual.getGatilho().getNome());
        assertEquals(expected.marca().nome(), actual.getMarca().getNome());
        assertEquals(expected.norma().codigo(), actual.getNorma().getCodigo());
        assertEquals(expected.fornecedor().nome(), actual.getFornecedor().getNome());
        assertEquals(expected.material(), actual.getMaterial());
        assertEquals(expected.modalidade(), actual.getModalidade());
    }

    private static Mosquetao mosquetao() {
        Formato formato = new Formato();
        formato.setId(1L);
        formato.setNome("Formato");
        TravaSeguranca trava = new TravaSeguranca();
        trava.setId(2L);
        trava.setNome("Trava");
        Gatilho gatilho = new Gatilho();
        gatilho.setId(3L);
        gatilho.setNome("Gatilho");
        Marca marca = new Marca();
        marca.setId(4L);
        marca.setNome("Marca");
        Norma norma = new Norma();
        norma.setId(5L);
        norma.setCodigo("Norma");
        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setId(6L);
        fornecedor.setNome("Fornecedor");

        Mosquetao mosquetao = new Mosquetao();
        mosquetao.setNome("Mosquetao A");
        mosquetao.setFormato(formato);
        mosquetao.setTravaSeguranca(trava);
        mosquetao.setGatilho(gatilho);
        mosquetao.setMarca(marca);
        mosquetao.setNorma(norma);
        mosquetao.setFornecedor(fornecedor);
        mosquetao.setMaterial(Material.ALUMINIO);
        mosquetao.setModalidade(Modalidade.ALPINISMO);
        return mosquetao;
    }
}
