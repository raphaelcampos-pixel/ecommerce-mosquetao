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

import org.acme.model.Fornecedor;
import org.acme.repository.FornecedorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.ws.rs.NotFoundException;

class FornecedorServiceImplTest {

    private FornecedorServiceImpl service;
    private FakeFornecedorRepository repository;

    @BeforeEach
    void setUp() {
        service = new FornecedorServiceImpl();
        repository = new FakeFornecedorRepository();
        service.repository = repository;
    }

    @Test
    void shouldCreateFornecedor() {
        Fornecedor fornecedor = criarFornecedor(null, "Fornecedor A", "12345678901234", "123456789");

        Fornecedor result = service.create(fornecedor);

        assertSame(fornecedor, result);
        assertNotNull(repository.findById(1L));
        assertEquals("Fornecedor A", repository.findById(1L).getNome());
    }

    @Test
    void shouldUpdateExistingFornecedor() {
        Fornecedor existente = criarFornecedor(1L, "Fornecedor Antigo", "12345678901234", "123456789");
        repository.add(existente);

        Fornecedor atualizado = criarFornecedor(1L, "Fornecedor Novo", "98765432109876", "987654321");
        service.update(1L, atualizado);

        Fornecedor salvo = repository.findById(1L);
        assertEquals("Fornecedor Novo", salvo.getNome());
        assertEquals("98765432109876", salvo.getCnpj());
        assertEquals("987654321", salvo.getTelefone());
    }

    @Test
    void shouldThrowExceptionWhenUpdatingUnknownFornecedor() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> service.update(99L, new Fornecedor()));

        assertEquals("O fornecedor nao pode ser atualizado.\nTente a pesquisa outra vez para 'atualizar'.",
                exception.getMessage());
    }

    @Test
    void shouldDeleteExistingFornecedor() {
        repository.add(criarFornecedor(1L, "Fornecedor A", "12345678901234", "123456789"));
        service.delete(1L);
        assertNull(repository.findById(1L));
    }

    @Test
    void shouldThrowNotFoundWhenDeletingUnknownFornecedor() {
        NotFoundException exception = assertThrows(NotFoundException.class, () -> service.delete(99L));

        assertEquals("O fornecedor nao pode ser deletado.\nTente a pesquisa outra vez para 'deletar'.",
                exception.getMessage());
    }

    @Test
    void shouldFindFornecedorById() {
        repository.add(criarFornecedor(1L, "Fornecedor A", "12345678901234", "123456789"));

        Fornecedor result = service.findById(1L);

        assertNotNull(result);
        assertEquals("Fornecedor A", result.getNome());
    }

    @Test
    void shouldThrowNotFoundWhenFindingUnknownFornecedorById() {
        NotFoundException exception = assertThrows(NotFoundException.class, () -> service.findById(99L));

        assertEquals("O fornecedor nao pode ser encontrado.\nTente a pesquisa outra vez para buscar o 'id'.",
                exception.getMessage());
    }

    @Test
    void shouldDelegateQueriesToRepository() {
        Fornecedor primeiro = criarFornecedor(1L, "Fornecedor A", "12345678901234", "123456789");
        Fornecedor segundo = criarFornecedor(2L, "Fornecedor B", "98765432109876", "987654321");
        repository.add(primeiro, segundo);

        assertEquals(List.of(primeiro), service.findByNome("Fornecedor A"));
        assertEquals(List.of(primeiro), service.findByCnpj("12345678901234"));
        assertEquals(List.of(primeiro), service.findByTelefone("123456789"));
        assertEquals(List.of(primeiro, segundo), service.findAll());
    }

    private static Fornecedor criarFornecedor(Long id, String nome, String cnpj, String telefone) {
        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setId(id);
        fornecedor.setNome(nome);
        fornecedor.setCnpj(cnpj);
        fornecedor.setTelefone(telefone);
        return fornecedor;
    }

    private static final class FakeFornecedorRepository extends FornecedorRepository {
        private final Map<Long, Fornecedor> fornecedores = new LinkedHashMap<>();
        private long nextId = 1L;

        void add(Fornecedor... fornecedores) {
            for (Fornecedor fornecedor : fornecedores) {
                Long id = fornecedor.getId() == null ? nextId++ : fornecedor.getId();
                fornecedor.setId(id);
                this.fornecedores.put(id, fornecedor);
            }
        }

        @Override
        public void persist(Fornecedor entity) {
            Long id = entity.getId() == null ? nextId++ : entity.getId();
            entity.setId(id);
            fornecedores.put(id, entity);
        }

        @Override
        public Fornecedor findById(Long id) {
            return fornecedores.get(id);
        }

        @Override
        public boolean deleteById(Long id) {
            return fornecedores.remove(id) != null;
        }

        @Override
        public List<Fornecedor> listAll() {
            return new ArrayList<>(fornecedores.values());
        }

        @Override
        public List<Fornecedor> findByNome(String nome) {
            return filterBy("nome", nome);
        }

        @Override
        public List<Fornecedor> findByCnpj(String cnpj) {
            return filterBy("cnpj", cnpj);
        }

        @Override
        public List<Fornecedor> findByTelefone(String telefone) {
            return filterBy("telefone", telefone);
        }

        private List<Fornecedor> filterBy(String campo, String valor) {
            return fornecedores.values()
                    .stream()
                    .filter(fornecedor -> {
                        String valorCampo = switch (campo) {
                            case "nome" -> fornecedor.getNome();
                            case "cnpj" -> fornecedor.getCnpj();
                            case "telefone" -> fornecedor.getTelefone();
                            default -> null;
                        };
                        return valorCampo != null && valorCampo.toLowerCase().contains(valor.toLowerCase());
                    })
                    .collect(Collectors.toList());
        }
    }

}
