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

import org.acme.model.Formato;
import org.acme.repository.FormatoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.ws.rs.NotFoundException;

class FormatoServiceImplTest {

    private FormatoServiceImpl service;
    private FakeFormatoRepository repository;

    @BeforeEach
    void setUp() {
        service = new FormatoServiceImpl();
        repository = new FakeFormatoRepository();
        service.repository = repository;
    }

    @Test
    void shouldCreateFormato() {
        Formato formato = criarFormato(null, "Formato A", "Cilindrica", 120L, 18L, 2.5D, new BigDecimal("35.90"));

        Formato result = service.create(formato);

        assertSame(formato, result);
        assertNotNull(repository.findById(1L));
        assertEquals("Formato A", repository.findById(1L).getNome());
    }

    @Test
    void shouldUpdateExistingFormato() {
        Formato existente = criarFormato(1L, "Formato Antigo", "Quadrada", 150L, 12L, 3.2D, new BigDecimal("40.00"));
        repository.add(existente);

        Formato atualizado = criarFormato(null, "Formato Novo", "Retangular", 200L, 24L, 4.0D, new BigDecimal("55.50"));
        service.update(1L, atualizado);

        Formato salvo = repository.findById(1L);
        assertEquals("Formato Novo", salvo.getNome());
        assertEquals("Retangular", salvo.getGeometria());
    }

    @Test
    void shouldThrowExceptionWhenUpdatingUnknownFormato() {
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> service.update(99L, new Formato()));

        assertEquals("O formato nao pode ser atualizado.\nTente a pesquisa outra vez para 'atualizar'.", exception.getMessage());
    }

    @Test
    void shouldDeleteExistingFormato() {
        repository.add(criarFormato(1L, "Formato A", "Redonda", 100L, 10L, 1.0D, new BigDecimal("20.00")));

        assertDoesNotThrow(() -> service.delete(1L));
        assertNull(repository.findById(1L));
    }

    @Test
    void shouldThrowNotFoundWhenDeletingUnknownFormato() {
        NotFoundException exception = assertThrows(NotFoundException.class, () -> service.delete(99L));

        assertEquals("O formato nao pode ser deletado.\nTente a pesquisa outra vez para 'deletar'.", exception.getMessage());
    }

    @Test
    void shouldFindFormatoById() {
        repository.add(criarFormato(1L, "Formato A", "Cilindrica", 130L, 14L, 2.0D, new BigDecimal("25.00")));

        Formato result = service.findById(1L);

        assertNotNull(result);
        assertEquals("Formato A", result.getNome());
    }

    @Test
    void shouldThrowNotFoundWhenFindingUnknownFormatoById() {
        NotFoundException exception = assertThrows(NotFoundException.class, () -> service.findById(99L));

        assertEquals("O formato nao pode ser encontrado.\nTente a pesquisa outra vez para buscar o 'id'.", exception.getMessage());
    }

    @Test
    void shouldDelegateQueriesToRepository() {
        Formato primeiro = criarFormato(1L, "Formato A", "Cilindrica", 120L, 12L, 2.5D, new BigDecimal("35.50"));
        Formato segundo = criarFormato(2L, "Formato B", "Retangular", 220L, 24L, 3.5D, new BigDecimal("60.00"));
        repository.add(primeiro, segundo);

        assertEquals(List.of(primeiro), service.findByNome("Formato A"));
        assertEquals(List.of(primeiro), service.findByGeometria("Cil"));
        assertEquals(List.of(primeiro), service.findByCargaDeRuptura(120L));
        assertEquals(List.of(primeiro), service.findByPrazoDeValidade(12L));
        assertEquals(List.of(primeiro), service.findByPeso(2.5D));
        assertEquals(List.of(primeiro), service.findByPreco(new BigDecimal("35.50")));
        assertEquals(List.of(primeiro, segundo), service.findAll());
    }

    private static Formato criarFormato(Long id, String nome, String geometria, Long cargaDeRuptura,
            Long prazoDeValidade, Double peso, BigDecimal preco) {
        Formato formato = new Formato();
        formato.setId(id);
        formato.setNome(nome);
        formato.setGeometria(geometria);
        formato.setCargaRuptura(cargaDeRuptura);
        formato.setPrazoDeValidade(prazoDeValidade);
        formato.setPeso(peso);
        formato.setPreco(preco);
        return formato;
    }

    private static final class FakeFormatoRepository extends FormatoRepository {
        private final Map<Long, Formato> formatos = new LinkedHashMap<>();
        private long nextId = 1L;

        void add(Formato... formatos) {
            for (Formato formato : formatos) {
                Long id = formato.getId() == null ? nextId++ : formato.getId();
                formato.setId(id);
                this.formatos.put(id, formato);
            }
        }

        @Override
        public void persist(Formato entity) {
            Long id = entity.getId() == null ? nextId++ : entity.getId();
            entity.setId(id);
            formatos.put(id, entity);
        }

        @Override
        public Formato findById(Long id) {
            return formatos.get(id);
        }

        @Override
        public boolean deleteById(Long id) {
            return formatos.remove(id) != null;
        }

        @Override
        public List<Formato> listAll() {
            return new ArrayList<>(formatos.values());
        }

        @Override
        public List<Formato> findByNome(String nome) {
            return filterBy("nome", nome);
        }

        @Override
        public List<Formato> findByGeometria(String geometria) {
            return filterBy("geometria", geometria);
        }

        @Override
        public List<Formato> findByCargaDeRuptura(Long cargaDeRuptura) {
            return formatos.values().stream()
                    .filter(formato -> formato.getCargaRuptura() != null && formato.getCargaRuptura().equals(cargaDeRuptura))
                    .collect(Collectors.toList());
        }

        @Override
        public List<Formato> findByPrazoDeValidade(Long prazoDeValidade) {
            return formatos.values().stream()
                    .filter(formato -> formato.getPrazoDeValidade() != null && formato.getPrazoDeValidade().equals(prazoDeValidade))
                    .collect(Collectors.toList());
        }

        @Override
        public List<Formato> findByPeso(Double peso) {
            return formatos.values().stream()
                    .filter(formato -> formato.getPeso() != null && formato.getPeso().equals(peso))
                    .collect(Collectors.toList());
        }

        @Override
        public List<Formato> findByPreco(BigDecimal preco) {
            return formatos.values().stream()
                    .filter(formato -> formato.getPreco() != null && formato.getPreco().compareTo(preco) == 0)
                    .collect(Collectors.toList());
        }

        private List<Formato> filterBy(String campo, String valor) {
            return formatos.values().stream()
                    .filter(formato -> {
                        String valorCampo = switch (campo) {
                            case "nome" -> formato.getNome();
                            case "geometria" -> formato.getGeometria();
                            default -> null;
                        };
                        return valorCampo != null && valorCampo.toLowerCase().contains(valor.toLowerCase());
                    })
                    .collect(Collectors.toList());
        }
    }
}
