package org.acme.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.acme.model.Gatilho;
import org.acme.repository.GatilhoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.ws.rs.NotFoundException;

public class GatilhoServiceImplTest {

    private GatilhoServiceImpl service;
    private FakeGatilhoRepository repository;

    @BeforeEach
    void setUp() {
        service = new GatilhoServiceImpl();
        repository = new FakeGatilhoRepository();
        service.repository = repository;
    }

    @Test
    void shouldCreateGatilho() {
        Gatilho gatilho = criarGatilho(null, "Gatilho A", 1.2, "Rosca", 120L, 10L, 2.0D, new BigDecimal("30.2"));

        Gatilho result = service.create(gatilho);

        assertSame(gatilho, result);
        assertNotNull(repository.findById(1L));
        assertEquals("Gatilho A", repository.findById(1L).getNome());
    }

    @Test
    void shouldUpdateExistingGatilho() {
        Gatilho existente = criarGatilho(1L, "Gatilho Antigo", 1.0, "Pressão", 100L, 5L, 1.5D, new BigDecimal("25.0"));
        repository.add(existente);

        Gatilho atualizado = criarGatilho(null, "Gatilho Novo", 2.0, "Oval", 200L, 10L, 2.0D, new BigDecimal("30.0"));
        service.update(1L, atualizado);

        Gatilho salvo = repository.findById(1L);
        assertEquals("Gatilho Novo", salvo.getNome());
        assertEquals(2.0, salvo.getEspessuraGatilho());
        assertEquals("Oval", salvo.getTipoAbertura());
        assertEquals(200L, salvo.getCargaRuptura());
        assertEquals(10L, salvo.getPrazoDeValidade());
        assertEquals(2.0D, salvo.getPeso());
        assertEquals(new BigDecimal("30.0"), salvo.getPreco());
    }

    @Test
    void shouldThrowExceptionWhenUpdatingUnknownGatilho() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> service.update(99L, new Gatilho()));
        assertEquals("O gatilho nao pode ser atualizado.\nTente a pesquisa outra vez para 'atualizar'.",
                exception.getMessage());
    }

    @Test
    void shouldDeleteExistingGatilho() {
        repository.add(criarGatilho(1L, "Gatilho A", 1.0, "Rosca", 100L, 5L, 1.5D, new BigDecimal("25.0")));

        assertDoesNotThrow(() -> service.delete(1L));
        assertNull(repository.findById(1L));
    }

    @Test
    void shouldThrowNotFoundWhenDeletingUnknownGatilho() {
        NotFoundException exception = assertThrows(NotFoundException.class, () -> service.delete(99L));

        assertEquals("O gatilho nao pode ser deletado.\nTente a pesquisa outra vez para 'deletar'.",
                exception.getMessage());
    }

    @Test
    void shouldFindGatilhoById() {
        repository.add(criarGatilho(1L, "Gatilho A", 1.0, "Rosca", 100L, 5L, 1.5D, new BigDecimal("25.0")));

        Gatilho result = service.findById(1L);

        assertNotNull(result);
        assertEquals("Gatilho A", result.getNome());
    }

    @Test
    void shouldTrowNotFoundWhenFindingUnknownGatilhoById() {
        NotFoundException exception = assertThrows(NotFoundException.class, () -> service.findById(99L));

        assertEquals("O gatilho nao pode ser encontrado.\nTente a pesquisa outra vez para buscar o 'id'.",
                exception.getMessage());
    }

    @Test
    void shouldDelegateQueriestoRepository() {
        Gatilho primeiro = criarGatilho(1L, "Gatilho A", 1.0, "Rosca", 100L, 5L, 1.5D, new BigDecimal("25.0"));
        Gatilho segundo = criarGatilho(2L, "Gatilho B", 1.5, "Pressão", 150L, 7L, 2.0D, new BigDecimal("30.0"));
        repository.add(primeiro, segundo);

        assertEquals(List.of(primeiro), service.findByNome("Gatilho A"));
        assertEquals(List.of(segundo), service.findByEspessuraGatilho(1.5));
        assertEquals(List.of(primeiro), service.findByTipoAbertura("Rosca"));
        assertEquals(List.of(primeiro), service.findByCargaDeRuptura(100L));
        assertEquals(List.of(segundo), service.findByPrazoDeValidade(7L));
        assertEquals(List.of(primeiro), service.findByPeso(1.5D));
        assertEquals(List.of(segundo), service.findByPreco(new BigDecimal("30.0")));
        assertEquals(List.of(primeiro, segundo), service.findAll());
    }

    private static Gatilho criarGatilho(Long id, String nome, Double espessuraGatilho, String tipoAbertura,
            Long cargaDeRuptura,
            Long prazoDeValidade, Double peso, BigDecimal preco) {
        Gatilho gatilho = new Gatilho();
        gatilho.setId(id);
        gatilho.setNome(nome);
        gatilho.setEspessuraGatilho(espessuraGatilho);
        gatilho.setTipoAbertura(tipoAbertura);
        gatilho.setCargaRuptura(cargaDeRuptura);
        gatilho.setPrazoDeValidade(prazoDeValidade);
        gatilho.setPeso(peso);
        gatilho.setPreco(preco);
        return gatilho;
    }

    private static final class FakeGatilhoRepository extends GatilhoRepository {
        private final Map<Long, Gatilho> gatilhos = new LinkedHashMap<>();
        private long nextId = 1L;

        void add(Gatilho... gatilhos) {
            for (Gatilho gatilho : gatilhos) {
                Long id = gatilho.getId() == null ? nextId++ : gatilho.getId();
                gatilho.setId(id);
                this.gatilhos.put(id, gatilho);
            }
        }

        @Override
        public void persist(Gatilho entity) {
            Long id = entity.getId() == null ? nextId++ : entity.getId();
            entity.setId(id);
            gatilhos.put(id, entity);
        }

        @Override
        public Gatilho findById(Long id) {
            return gatilhos.get(id);
        }

        @Override
        public boolean deleteById(Long id) {
            return gatilhos.remove(id) != null;
        }

        @Override
        public List<Gatilho> listAll() {
            return new ArrayList<>(gatilhos.values());
        }

        @Override
        public List<Gatilho> findByNome(String nome) {
            return filterBy("nome", nome);
        }

        @Override
        public List<Gatilho> findByEspessuraGatilho(Double espessuraGatilho) {
            return gatilhos.values().stream()
                    .filter(gatilho -> gatilho.getEspessuraGatilho() != null
                            && gatilho.getEspessuraGatilho().equals(espessuraGatilho))
                    .collect(Collectors.toList());
        }

        @Override
        public List<Gatilho> findByTipoAbertura(String tipoAbertura) {
            return filterBy("tipoAbertura", tipoAbertura);
        }

        @Override
        public List<Gatilho> findByCargaDeRuptura(Long cargaDeRuptura) {
            return gatilhos.values().stream()
                    .filter(gatilho -> gatilho.getCargaRuptura() != null
                            && gatilho.getCargaRuptura().equals(cargaDeRuptura))
                    .collect(Collectors.toList());
        }

        @Override
        public List<Gatilho> findByPrazoDeValidade(Long prazoDeValidade) {
            return gatilhos.values().stream()
                    .filter(gatilho -> gatilho.getPrazoDeValidade() != null
                            && gatilho.getPrazoDeValidade().equals(prazoDeValidade))
                    .collect(Collectors.toList());
        }

        @Override
        public List<Gatilho> findByPeso(Double peso) {
            return gatilhos.values().stream()
                    .filter(gatilho -> gatilho.getPeso() != null && gatilho.getPeso().equals(peso))
                    .collect(Collectors.toList());
        }

        @Override
        public List<Gatilho> findByPreco(BigDecimal preco) {
            return gatilhos.values().stream()
                    .filter(gatilho -> gatilho.getPreco() != null && gatilho.getPreco().compareTo(preco) == 0)
                    .collect(Collectors.toList());
        }

        private List<Gatilho> filterBy(String campo, String valor) {
            return gatilhos.values().stream()
                    .filter(gatilho -> {
                        String valorCampo = switch (campo) {
                            case "nome" -> gatilho.getNome();
                            case "tipoAbertura" -> gatilho.getTipoAbertura();
                            default -> null;
                        };
                        return valorCampo != null && valorCampo.equals(valor);
                    })
                    .collect(Collectors.toList());
        }

    }

}
