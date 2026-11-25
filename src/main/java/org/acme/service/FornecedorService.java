package org.acme.service;

import java.util.List;

import org.acme.model.Fornecedor;

public interface FornecedorService {
    Fornecedor create(Fornecedor fornecedor);
    void update(Long id, Fornecedor fornecedor);
    void delete(Long id);
    Fornecedor findById(Long id);
    List<Fornecedor> findByNome(String nome);
    List<Fornecedor> findByCnpj(String cnpj);
    List<Fornecedor> findByTelefone(String telefone);
    List<Fornecedor> findAll();     
} 
