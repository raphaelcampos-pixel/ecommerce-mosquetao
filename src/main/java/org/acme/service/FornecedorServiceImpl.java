package org.acme.service;

import java.util.List;

import org.acme.model.Fornecedor;
import org.acme.repository.FornecedorRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class FornecedorServiceImpl implements FornecedorService {

    @Inject
    FornecedorRepository repository;

    @Override
    @Transactional
    public Fornecedor create(Fornecedor fornecedor) {
        repository.persist(fornecedor);
        return fornecedor;
    }

    @Override
    @Transactional
    public void update(Long id, Fornecedor fornecedor) {
        Fornecedor fornecedorNovo = repository.findById(id);
        if (fornecedorNovo == null)
            throw new RuntimeException(
                    "O fornecedor nao pode ser atualizado.\nTente a pesquisa outra vez para 'atualizar'.");
        fornecedorNovo.setId(fornecedor.getId());
        fornecedorNovo.setNome(fornecedor.getNome());
        fornecedorNovo.setCnpj(fornecedor.getCnpj());
        fornecedorNovo.setTelefone(fornecedor.getTelefone());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repository.deleteById(id))
            throw new NotFoundException(
                    "O fornecedor nao pode ser deletado.\nTente a pesquisa outra vez para 'deletar'.");
    }

    @Override
    public Fornecedor findById(Long id) {
        Fornecedor fornecedor = repository.findById(id);
        if (fornecedor == null)
            throw new NotFoundException("O fornecedor nao pode ser encontrado.\nTente a pesquisa outra vez para buscar o 'id'.");
        return fornecedor;
    }
    
    @Override
    public List<Fornecedor> findByNome(String nome) {
        return repository.findByNome(nome);
    }

    @Override
    public List<Fornecedor> findByCnpj(String cnpj) {
        return repository.findByCnpj(cnpj);
    }

    @Override
    public List<Fornecedor> findByTelefone(String telefone) {
        return repository.findByTelefone(telefone);
    }
    
    @Override
    public List<Fornecedor> findAll() {
        return repository.listAll();
    }
}
