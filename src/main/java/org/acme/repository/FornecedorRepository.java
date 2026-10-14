package org.acme.repository;

import java.util.List;

import org.acme.model.Fornecedor;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped 
public class FornecedorRepository implements PanacheRepository<Fornecedor>{
    public List<Fornecedor> findByNome(String nome){
        return find("upper(fornecedor.nome) LIKE upper(?1)", "%" + nome + "%").list();
    }

    public List<Fornecedor> findByCnpj(String cnpj){
        return find("upper(fornecedor.cnpj) LIKE upper(?1)", "%" + cnpj + "%").list();
    }

    public List<Fornecedor> findByTelefone(String telefone){
        return find("upper(fornecedor.telefone) LIKE upper(?1)", "%" + telefone + "%").list();
    }
}
