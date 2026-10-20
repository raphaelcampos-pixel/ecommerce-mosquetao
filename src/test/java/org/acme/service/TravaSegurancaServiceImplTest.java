package org.acme.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.acme.model.TravaSeguranca;
import org.acme.repository.TravaSegurancaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.ws.rs.NotFoundException;

class TravaSegurancaServiceImplTest {

    private TravaSegurancaServiceImpl service;
    private FakeTravaSegurancaRepository repository;

    @BeforeEach
    void setUp() {
        service = new TravaSegurancaServiceImpl();
        repository = new FakeTravaSegurancaRepository();
        service.repository = repository;
    }

    @Test
    void shouldCreateTravaSeguranca() {
        TravaSeguranca travaSeguranca = criarTravaSeguranca(null, "Trava automática");

        TravaSeguranca result = service.create(travaSeguranca);

        assertSame(travaSeguranca, result);
        assertSame(travaSeguranca, repository.findById(1L));
    }

    @Test
    void shouldUpdateExistingTravaSeguranca() {
        repository.add(criarTravaSeguranca(1L, "Trava antiga"));
        TravaSeguranca atualizada = criarTravaSeguranca(null, "Trava nova");

        service.update(1L, atualizada);

        assertEquals("Trava nova", repository.findById(1L).getNome());
    }

    @Test
    void shouldThrowExceptionWhenUpdatingUnknownTravaSeguranca() {
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> service.update(99L, new TravaSeguranca()));

        assertEquals("A trava-seguranca nao pode ser atualizada.\nTente a pesquisa outra vez para 'atualizar'.",
                exception.getMessage());
    }

    @Test
    void shouldDeleteExistingTravaSeguranca() {
        repository.add(criarTravaSeguranca(1L, "Trava automática"));

        service.delete(1L);

        assertNull(repository.findById(1L));
    }

    @Test
    void shouldThrowNotFoundWhenDeletingUnknownTravaSeguranca() {
        NotFoundException exception = assertThrows(NotFoundException.class, () -> service.delete(99L));

        assertEquals("A trava-seguranca nao pode ser deletada.\nTente a pesquisa outra vez para 'deletar'.",
                exception.getMessage());
    }

    @Test
    void shouldFindTravaSegurancaById() {
        TravaSeguranca travaSeguranca = criarTravaSeguranca(1L, "Trava automática");
        repository.add(travaSeguranca);

        assertSame(travaSeguranca, service.findById(1L));
    }

    @Test
    void shouldThrowNotFoundWhenFindingUnknownTravaSegurancaById() {
        NotFoundException exception = assertThrows(NotFoundException.class, () -> service.findById(99L));

        assertEquals(
                "A trava-seguranca nao pode ser encontrada.\nTente a pesquisa outra vez para buscar o 'id'.",
                exception.getMessage());
    }

    @Test
    void shouldDelegateQueriesToRepository() {
        TravaSeguranca travaSeguranca = criarTravaSeguranca(1L, "Trava automática");
        repository.add(travaSeguranca);
        repository.queryResult = List.of(travaSeguranca);

        assertEquals(List.of(travaSeguranca), service.findByNome("Trava"));
        assertEquals("nome", repository.lastQuery);
        assertEquals("Trava", repository.lastValue);
        assertEquals(List.of(travaSeguranca), service.findByNumeroPassos(3));
        assertEquals("numeroPassos", repository.lastQuery);
        assertEquals(3, repository.lastValue);
        assertEquals(List.of(travaSeguranca), service.findByCargaDeRuptura(2500L));
        assertEquals("cargaDeRuptura", repository.lastQuery);
        assertEquals(2500L, repository.lastValue);
        assertEquals(List.of(travaSeguranca), service.findByPrazoDeValidade(10L));
        assertEquals("prazoDeValidade", repository.lastQuery);
        assertEquals(10L, repository.lastValue);
        assertEquals(List.of(travaSeguranca), service.findByPeso(0.5));
        assertEquals("peso", repository.lastQuery);
        assertEquals(0.5, repository.lastValue);
        BigDecimal preco = new BigDecimal("45.90");
        assertEquals(List.of(travaSeguranca), service.findByPreco(preco));
        assertEquals("preco", repository.lastQuery);
        assertSame(preco, repository.lastValue);
        assertEquals(List.of(travaSeguranca), service.findAll());
    }

    private static TravaSeguranca criarTravaSeguranca(Long id, String nome) {
        TravaSeguranca travaSeguranca = new TravaSeguranca();
        travaSeguranca.setId(id);
        travaSeguranca.setNome(nome);
        return travaSeguranca;
    }

    private static final class FakeTravaSegurancaRepository extends TravaSegurancaRepository {
        private final Map<Long, TravaSeguranca> travas = new LinkedHashMap<>();
        private long nextId = 1L;
        private List<TravaSeguranca> queryResult = List.of();
        private String lastQuery;
        private Object lastValue;

        void add(TravaSeguranca... travas) {
            for (TravaSeguranca trava : travas) {
                Long id = trava.getId() == null ? nextId++ : trava.getId();
                trava.setId(id);
                this.travas.put(id, trava);
            }
        }

        @Override
        public void persist(TravaSeguranca entity) {
            Long id = entity.getId() == null ? nextId++ : entity.getId();
            entity.setId(id);
            travas.put(id, entity);
        }

        @Override
        public TravaSeguranca findById(Long id) {
            return travas.get(id);
        }

        @Override
        public boolean deleteById(Long id) {
            return travas.remove(id) != null;
        }

        @Override
        public List<TravaSeguranca> listAll() {
            return new ArrayList<>(travas.values());
        }

        @Override
        public List<TravaSeguranca> findByNome(String nome) {
            return recordQuery("nome", nome);
        }

        @Override
        public List<TravaSeguranca> findByNumeroPassos(Integer numeroPassos) {
            return recordQuery("numeroPassos", numeroPassos);
        }

        @Override
        public List<TravaSeguranca> findByCargaDeRuptura(Long cargaDeRuptura) {
            return recordQuery("cargaDeRuptura", cargaDeRuptura);
        }

        @Override
        public List<TravaSeguranca> findByPrazoDeValidade(Long prazoDeValidade) {
            return recordQuery("prazoDeValidade", prazoDeValidade);
        }

        @Override
        public List<TravaSeguranca> findByPeso(Double peso) {
            return recordQuery("peso", peso);
        }

        @Override
        public List<TravaSeguranca> findByPreco(BigDecimal preco) {
            return recordQuery("preco", preco);
        }

        private List<TravaSeguranca> recordQuery(String query, Object value) {
            lastQuery = query;
            lastValue = value;
            return queryResult;
        }
    }
}