package org.acme.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.acme.model.Norma;
import org.acme.repository.NormaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.ws.rs.NotFoundException;

class NormaServiceImplTest {

    private NormaServiceImpl service;
    private FakeNormaRepository repository;

    @BeforeEach
    void setUp() {
        service = new NormaServiceImpl();
        repository = new FakeNormaRepository();
        service.repository = repository;
    }

    @Test
    void shouldCreateNorma() {
        Norma norma = criarNorma(null, "EN 12275");

        Norma result = service.create(norma);

        assertSame(norma, result);
        assertSame(norma, repository.findById(1L));
    }

    @Test
    void shouldUpdateExistingNorma() {
        Norma existente = criarNorma(1L, "EN 12275");
        repository.add(existente);
        
        Norma atualizada = criarNorma(null, "UIAA 121");
        service.update(1L, atualizada);

        Norma salva = repository.findById(1L);
        assertEquals("UIAA 121", salva.getCodigo());
    }

    @Test
    void shouldThrowExceptionWhenUpdatingUnknownNorma() {
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> service.update(99L, new Norma()));

        assertEquals("A norma nao pode ser atualizada.\nTente a pesquisa outra vez para 'atualizar'.",
                exception.getMessage());
    }

    @Test
    void shouldDeleteExistingNorma() {
        repository.add(criarNorma(1L, "EN 12275"));

        service.delete(1L);

        assertNull(repository.findById(1L));
    }

    @Test
    void shouldThrowNotFoundWhenDeletingUnknownNorma() {
        NotFoundException exception = assertThrows(NotFoundException.class, () -> service.delete(99L));

        assertEquals("A norma nao pode ser deletada.\nTente a pesquisa outra vez para 'deletar'.",
                exception.getMessage());
    }

    @Test
    void shouldFindNormaById() {
        Norma norma = criarNorma(1L, "EN 12275");
        repository.add(norma);

        assertSame(norma, service.findById(1L));
    }

    @Test
    void shouldThrowNotFoundWhenFindingUnknownNormaById() {
        NotFoundException exception = assertThrows(NotFoundException.class, () -> service.findById(99L));

        assertEquals("A norma nao pode ser encontrada.\nTente a pesquisa outra vez para buscar o 'id'.",
                exception.getMessage());
    }

    @Test
    void shouldDelegateQueriesToRepository() {
        Norma norma = criarNorma(1L, "EN 12275");
        repository.add(norma);

        assertEquals(List.of(norma), service.findByCodigo("EN"));
        assertEquals(List.of(norma), service.findAll());
    }

    private static Norma criarNorma(Long id, String codigo) {
        Norma norma = new Norma();
        norma.setId(id);
        norma.setCodigo(codigo);
        return norma;
    }

    private static final class FakeNormaRepository extends NormaRepository {
        private final Map<Long, Norma> normas = new LinkedHashMap<>();
        private long nextId = 1L;

        void add(Norma... normas) {
            for (Norma norma : normas) {
                Long id = norma.getId() == null ? nextId++ : norma.getId();
                norma.setId(id);
                this.normas.put(id, norma);
            }
        }

        @Override
        public void persist(Norma entity) {
            Long id = entity.getId() == null ? nextId++ : entity.getId();
            entity.setId(id);
            normas.put(id, entity);
        }

        @Override
        public Norma findById(Long id) {
            return normas.get(id);
        }

        @Override
        public boolean deleteById(Long id) {
            return normas.remove(id) != null;
        }

        @Override
        public List<Norma> listAll() {
            return new ArrayList<>(normas.values());
        }

        @Override
        public List<Norma> findByCodigo(String codigo) {
            return normas.values().stream()
                    .filter(norma -> norma.getCodigo() != null
                            && norma.getCodigo().toLowerCase().contains(codigo.toLowerCase()))
                    .toList();
        }
    }
}