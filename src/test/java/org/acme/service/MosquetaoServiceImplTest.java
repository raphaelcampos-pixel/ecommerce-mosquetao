package org.acme.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.acme.model.DefaultEntity;
import org.acme.model.Formato;
import org.acme.model.Fornecedor;
import org.acme.model.Gatilho;
import org.acme.model.Marca;
import org.acme.model.Mosquetao;
import org.acme.model.Norma;
import org.acme.model.TravaSeguranca;
import org.acme.repository.MosquetaoRepository;import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.ws.rs.NotFoundException;

class MosquetaoServiceImplTest {

    private MosquetaoServiceImpl service;
    private FakeMosquetaoRepository repository;

    @BeforeEach
    void setUp() {
        service = new MosquetaoServiceImpl();
        repository = new FakeMosquetaoRepository();
        service.repository = repository;
    }

    @Test
    void shouldCreateMosquetao() {
        Mosquetao mosquetao = criarMosquetao("Mosquetao A");

        Mosquetao result = service.create(mosquetao);

        assertSame(mosquetao, result);
        assertSame(mosquetao, repository.findById(1L));
    }

    @Test
    void shouldUpdateExistingMosquetao() {
        Mosquetao existente = criarMosquetao("Mosquetao Antigo");
        repository.add(existente);
        Mosquetao atualizado = criarMosquetao("Mosquetao Novo");

        service.update(1L, atualizado);

        Mosquetao salvo = repository.findById(1L);
        assertEquals("Mosquetao Novo", salvo.getNome());
        assertSame(atualizado.getMarca(), salvo.getMarca());
        assertSame(atualizado.getFornecedor(), salvo.getFornecedor());
        assertSame(atualizado.getNorma(), salvo.getNorma());
    }

    @Test
    void shouldThrowNotFoundWhenUpdatingUnknownMosquetao() {
        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> service.update(99L, new Mosquetao()));

        assertEquals("O mosquetao nao pode ser atualizado.\nTente a pesquisa outra vez para 'atualizar' o item.",
                exception.getMessage());
    }

    @Test
    void shouldDeleteExistingMosquetao() {
        repository.add(criarMosquetao("Mosquetao A"));

        service.delete(1L);

        assertNull(repository.findById(1L));
    }

    @Test
    void shouldThrowNotFoundWhenDeletingUnknownMosquetao() {
        NotFoundException exception = assertThrows(NotFoundException.class, () -> service.delete(99L));

        assertEquals("O mosquetao nao pode ser deletado.\nTente a pesquisa outra vez para 'deletar' o item.",
                exception.getMessage());
    }

    @Test
    void shouldFindMosquetaoById() {
        Mosquetao mosquetao = criarMosquetao("Mosquetao A");
        repository.add(mosquetao);

        assertSame(mosquetao, service.findById(1L));
    }

    @Test
    void shouldThrowNotFoundWhenFindingUnknownMosquetaoById() {
        NotFoundException exception = assertThrows(NotFoundException.class, () -> service.findById(99L));

        assertEquals(
                "O mosquetao nao pode ser encontrado.\nTente a pesquisa outra vez para buscar o 'id' do item.",
                exception.getMessage());
    }

    @Test
    void shouldDelegateQueriesToRepository() {
        Mosquetao mosquetao = criarMosquetao("Mosquetao A");
        repository.add(mosquetao);

        assertEquals(List.of(mosquetao), service.findByNome("Mosquetao"));
        assertEquals(List.of(mosquetao), service.findAll());

        repository.listResult = List.of(mosquetao);
        assertEquals(List.of(mosquetao), service.findByFormatoId(1L));
        assertEquals("formato.id", repository.lastQuery);
        assertEquals(1L, repository.lastParams[0]);
        assertEquals(List.of(mosquetao), service.findByTravaSegurancaId(2L));
        assertEquals("travaSeguranca.id", repository.lastQuery);
        assertEquals(2L, repository.lastParams[0]);
        assertEquals(List.of(mosquetao), service.findByGatilhoId(3L));
        assertEquals("gatilho.id", repository.lastQuery);
        assertEquals(3L, repository.lastParams[0]);
        assertEquals(List.of(mosquetao), service.findByMarcaId(4L));
        assertEquals("marca.id", repository.lastQuery);
        assertEquals(4L, repository.lastParams[0]);
        assertEquals(List.of(mosquetao), service.findByNormaId(5L));
        assertEquals("norma.id", repository.lastQuery);
        assertEquals(5L, repository.lastParams[0]);
        assertEquals(List.of(mosquetao), service.findByFornecedorId(6L));
        assertEquals("fornecedor.id", repository.lastQuery);
        assertEquals(6L, repository.lastParams[0]);
    }

    @Test
    void shouldThrowNotFoundWhenFilteringByNullRelatedEntityId() {
        assertThrows(NotFoundException.class, () -> service.findByFormatoId(null));
        assertThrows(NotFoundException.class, () -> service.findByTravaSegurancaId(null));
        assertThrows(NotFoundException.class, () -> service.findByGatilhoId(null));
        assertThrows(NotFoundException.class, () -> service.findByMarcaId(null));
        assertThrows(NotFoundException.class, () -> service.findByNormaId(null));
        assertThrows(NotFoundException.class, () -> service.findByFornecedorId(null));
    }

    private static Mosquetao criarMosquetao(String nome) {
        Mosquetao mosquetao = new Mosquetao();
        mosquetao.setNome(nome);
        mosquetao.setMarca(new Marca());
        mosquetao.setFornecedor(new Fornecedor());
        mosquetao.setNorma(new Norma());
        mosquetao.setFormato(new Formato());
        mosquetao.setTravaSeguranca(new TravaSeguranca());
        mosquetao.setGatilho(new Gatilho());
        return mosquetao;
    }

    private static final class FakeMosquetaoRepository extends MosquetaoRepository {
        private final Map<Long, Mosquetao> mosquetoes = new LinkedHashMap<>();
        private long nextId = 1L;
        private List<Mosquetao> listResult = List.of();
        private String lastQuery;
        private Object[] lastParams = new Object[0];

        void add(Mosquetao... mosquetoes) {
            for (Mosquetao mosquetao : mosquetoes) {
                Long id = mosquetao.getId() == null ? nextId++ : mosquetao.getId();
                mosquetao.setId(id);
                this.mosquetoes.put(id, mosquetao);
            }
        }

        @Override
        public void persist(Mosquetao entity) {
            Long id = entity.getId() == null ? nextId++ : entity.getId();
            entity.setId(id);
            mosquetoes.put(id, entity);
        }

        @Override
        public Mosquetao findById(Long id) {
            return mosquetoes.get(id);
        }

        @Override
        public boolean deleteById(Long id) {
            return mosquetoes.remove(id) != null;
        }

        @Override
        public List<Mosquetao> listAll() {
            return new ArrayList<>(mosquetoes.values());
        }

        @Override
        public List<Mosquetao> findByNome(String nome) {
            return mosquetoes.values().stream()
                    .filter(mosquetao -> mosquetao.getNome() != null
                            && mosquetao.getNome().toLowerCase().contains(nome.toLowerCase()))
                    .toList();
        }

        @Override
        public List<Mosquetao> list(String query, Object... params) {
            lastQuery = query;
            lastParams = params;
            return listResult;
        }

        @Override
        public <T extends DefaultEntity> T resolverReferencia(T referencia) {
            return referencia;
        }
    }
}
