package org.acme.service;

import java.util.List;

import org.acme.model.Marca;
import org.acme.repository.MarcaRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class MarcaServiceImpl implements MarcaService {

    @Inject
    MarcaRepository repository;

    @Override
    @Transactional
    public Marca create(Marca marca) {
        repository.persist(marca);
        return marca;
    }

    @Override
    @Transactional
    public void update(Long id, Marca marca) {
        Marca marcaNova = repository.findById(id);
        if (marcaNova == null)
            throw new RuntimeException(
                    "A marca nao pode ser atualizada.\nTente a pesquisa outra vez para 'atualizar'.");
        marcaNova.setId(marca.getId());
        marcaNova.setNome(marca.getNome());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repository.deleteById(id))
            throw new NotFoundException("A marca nao pode ser deletada.\nTente a pesquisa outra vez para 'deletar'.");
    }

    @Override
    public Marca findById(Long id) {
        Marca marca = repository.findById(id);
        if (marca == null)
            throw new NotFoundException(
                    "A marca nao pode ser encontrada.\nTente a pesquisa outra vez para buscar o 'id'.");
        return marca;
    }

    @Override
    public List<Marca> findByNome(String nome) {
        return repository.findByNomeMarca(nome);
    }

    @Override
    public List<Marca> findAll() {
        return repository.listAll();
    }
}
