package org.acme.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.acme.model.Marca;
import org.acme.repository.MarcaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.ws.rs.NotFoundException;

class MarcaServiceImplTest {

    private MarcaServiceImpl service;
    private FakeMarcaRepository repository;

    @BeforeEach
    void setUp() {
        service = new MarcaServiceImpl();
        repository = new FakeMarcaRepository();
        service.repository = repository;
    }

    @Test
    void shouldCreateMarca() {
        Marca marca = criarMarca(null, "Marca A");

        Marca result = service.create(marca);

        assertSame(marca, result);
        assertNotNull(repository.findById(1L));
        assertEquals("Marca A", repository.findById(1L).getNome());
    }

    @Test
    void shouldUpdateExistingMarca() {
        Marca existente = criarMarca(1L, "Marca Antiga");
        repository.add(existente);

        Marca atualizado = criarMarca(null, "Marca Nova");
        service.update(1L, atualizado);

        Marca salvo = repository.findById(1L);
        assertEquals("Marca Nova", salvo.getNome());
    }

    @Test
    void shouldThrowExceptionWhenUpdatingUnknownMarca() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> service.update(99L, new Marca()));

        assertEquals("A marca nao pode ser atualizada.\nTente a pesquisa outra vez para 'atualizar'.",
                exception.getMessage());
    }

    @Test
    void shouldDeleteExistingMarca() {
        repository.add(criarMarca(1L, "Marca A"));
        service.delete(1L);
        assertNull(repository.findById(1L));
    }

    @Test
    void shouldThrowNotFoundWhenDeletingUnknownMarca() {
        NotFoundException exception = assertThrows(NotFoundException.class, () -> service.delete(99L));

        assertEquals("A marca nao pode ser deletada.\nTente a pesquisa outra vez para 'deletar'.",
                exception.getMessage());
    }

    @Test
    void shouldFindMarcaById() {
        repository.add(criarMarca(1L, "Marca A"));

        Marca result = service.findById(1L);

        assertNotNull(result);
        assertEquals("Marca A", result.getNome());
    }

    @Test
    void shouldThrowNotFoundWhenFindingUnknownMarcaById() {
        NotFoundException exception = assertThrows(NotFoundException.class, () -> service.findById(99L));

        assertEquals("A marca nao pode ser encontrada.\nTente a pesquisa outra vez para buscar o 'id'.",
                exception.getMessage());
    }

    @Test
    void shouldDelegateQueriesToRepository() {
        Marca primeiro = criarMarca(1L, "Marca A");
        Marca segundo = criarMarca(2L, "Marca B");
        repository.add(primeiro, segundo);

        assertEquals(List.of(primeiro), service.findByNome("Marca A"));
        assertEquals(List.of(primeiro, segundo), service.findAll());
    }

    private static Marca criarMarca(Long id, String nome) {
        Marca marca = new Marca();
        marca.setId(id);
        marca.setNome(nome);
        return marca;
    }

    private static final class FakeMarcaRepository extends MarcaRepository {
        private final Map<Long, Marca> marcas = new LinkedHashMap<>();
        private long nextId = 1L;

        void add(Marca... marcas) {
            for (Marca marca : marcas) {
                Long id = marca.getId() == null ? nextId++ : marca.getId();
                marca.setId(id);
                this.marcas.put(id, marca);
            }
        }

        @Override
        public void persist(Marca entity) {
            Long id = entity.getId() == null ? nextId++ : entity.getId();
            entity.setId(id);
            marcas.put(id, entity);
        }

        @Override
        public Marca findById(Long id) {
            return marcas.get(id);
        }

        @Override
        public boolean deleteById(Long id) {
            return marcas.remove(id) != null;
        }

        @Override
        public List<Marca> listAll() {
            return new ArrayList<>(marcas.values());
        }

        @Override
        public List<Marca> findByNomeMarca(String nomeMarca) {
            return filterBy("nome", nomeMarca);

        }

        private List<Marca> filterBy(String campo, String valor) {
            return marcas.values()
                    .stream()
                    .filter(marca -> {
                        String valorCampo = switch (campo) {
                            case "nome" -> marca.getNome();
                            default -> null;
                        };
                        return valorCampo != null && valorCampo.toLowerCase().contains(valor.toLowerCase());
                    })
                    .collect(Collectors.toList());
        }
    }

}
