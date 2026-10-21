package org.acme.resource;

import static org.acme.resource.ResourceTestSupport.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.acme.dto.MosquetaoDTO;
import org.acme.dto.MosquetaoResponseDTO;
import org.acme.model.Formato;
import org.acme.model.Fornecedor;
import org.acme.model.Gatilho;
import org.acme.model.Marca;
import org.acme.model.Material;
import org.acme.model.Modalidade;
import org.acme.model.Mosquetao;
import org.acme.model.Norma;
import org.acme.model.TravaSeguranca;
import org.acme.service.FormatoService;
import org.acme.service.FornecedorService;
import org.acme.service.GatilhoService;
import org.acme.service.MarcaService;
import org.acme.service.MosquetaoService;
import org.acme.service.NormaService;
import org.acme.service.TravaSegurancaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MosquetaoResourceTest {

    private final ServiceStub stub = new ServiceStub();
    private final ServiceStub formatoStub = new ServiceStub();
    private final ServiceStub travaStub = new ServiceStub();
    private final ServiceStub gatilhoStub = new ServiceStub();
    private final ServiceStub marcaStub = new ServiceStub();
    private final ServiceStub normaStub = new ServiceStub();
    private final ServiceStub fornecedorStub = new ServiceStub();
    private final MosquetaoResource resource = new MosquetaoResource();
    private final Mosquetao mosquetao = mosquetao();

    @BeforeEach
    void setUp() {
        resource.service = stub.as(MosquetaoService.class);
        resource.formatoService = formatoStub.as(FormatoService.class);
        resource.travaSegurancaService = travaStub.as(TravaSegurancaService.class);
        resource.gatilhoService = gatilhoStub.as(GatilhoService.class);
        resource.marcaService = marcaStub.as(MarcaService.class);
        resource.normaService = normaStub.as(NormaService.class);
        resource.fornecedorService = fornecedorStub.as(FornecedorService.class);

        formatoStub.returns("findById", mosquetao.getFormato());
        travaStub.returns("findById", mosquetao.getTravaSeguranca());
        gatilhoStub.returns("findById", mosquetao.getGatilho());
        marcaStub.returns("findById", mosquetao.getMarca());
        normaStub.returns("findById", mosquetao.getNorma());
        fornecedorStub.returns("findById", mosquetao.getFornecedor());
    }

    @Test
    void shouldReturnMappedResultsForEveryReadEndpoint() {
        stub.returns("findAll", List.of(mosquetao))
                .returns("findByNome", List.of(mosquetao))
                .returns("findByFormato", List.of(mosquetao))
                .returns("findByTravaDeSeguranca", List.of(mosquetao))
                .returns("findByGatilho", List.of(mosquetao))
                .returns("findByMarca", List.of(mosquetao))
                .returns("findByNorma", List.of(mosquetao))
                .returns("findByFornecedor", List.of(mosquetao))
                .returns("findById", mosquetao);

        assertListResponse(resource.listar(), 1);
        assertListResponse(resource.buscarPorNome("Mosquetao A"), 1);
        assertListResponse(resource.buscarPorFormato(1), 1);
        assertListResponse(resource.buscarPorTravaDeSeguranca(2), 1);
        assertListResponse(resource.buscarPorGatilho(3), 1);
        assertListResponse(resource.buscarPorMarca(4), 1);
        assertListResponse(resource.buscarPorNorma(5), 1);
        assertListResponse(resource.buscarPorFornecedor(6), 1);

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
        assertEmptyList(resource.buscarPorFormato(99));
        assertEmptyList(resource.buscarPorTravaDeSeguranca(99));
        assertEmptyList(resource.buscarPorGatilho(99));
        assertEmptyList(resource.buscarPorMarca(99));
        assertEmptyList(resource.buscarPorNorma(99));
        assertEmptyList(resource.buscarPorFornecedor(99));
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
    void shouldPropagateFailuresFromServiceAndRelatedLookups() {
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

        var relationFailure = new jakarta.ws.rs.NotFoundException("missing formato");
        formatoStub.fails("findById", relationFailure);
        assertServiceFailure(() -> resource.inserir(dto()), relationFailure);
    }

    private static MosquetaoDTO dto() {
        return new MosquetaoDTO("Mosquetao B", 1L, 2L, 3L, 4L, 5L, 6L, Material.ALUMINIO,
                Modalidade.ALPINISMO);
    }

    private void assertMappedMosquetao(Mosquetao actual, MosquetaoDTO expected) {
        assertEquals(expected.nome(), actual.getNome());
        assertSame(mosquetao.getFormato(), actual.getFormato());
        assertSame(mosquetao.getTravaSeguranca(), actual.getTravaSeguranca());
        assertSame(mosquetao.getGatilho(), actual.getGatilho());
        assertSame(mosquetao.getMarca(), actual.getMarca());
        assertSame(mosquetao.getNorma(), actual.getNorma());
        assertSame(mosquetao.getFornecedor(), actual.getFornecedor());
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
