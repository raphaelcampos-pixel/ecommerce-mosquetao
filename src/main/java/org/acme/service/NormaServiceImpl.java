package org.acme.service;

import java.util.List;

import org.acme.model.Norma;
import org.acme.repository.NormaRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class NormaServiceImpl implements NormaService {

    @Inject
    NormaRepository repository;

    @Override
    @Transactional
    public Norma create(Norma norma) {
        repository.persist(norma);
        return norma;
    }

    @Override
    @Transactional
    public void update(Long id, Norma norma) {
        Norma normaNova = repository.findById(id);
        if (normaNova == null)
            throw new RuntimeException(
                    "A norma nao pode ser atualizada.\nTente a pesquisa outra vez para 'atualizar'.");
        normaNova.setId(norma.getId());
        normaNova.setCodigo(norma.getCodigo());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repository.deleteById(id))
            throw new NotFoundException("A norma nao pode ser deletada.\nTente a pesquisa outra vez para 'deletar'.");
    }

    @Override
    public Norma findById(Long id) {
        Norma norma = repository.findById(id);
        if (norma == null)
            throw new NotFoundException(
                    "A norma nao pode ser encontrada.\nTente a pesquisa outra vez para buscar o 'id'.");
        return norma;
    }

    @Override
    public List<Norma> findByCodigo(String codigo) {
        return repository.findByCodigo(codigo);
    }

    @Override
    public List<Norma> findAll() {
        return repository.listAll();
    }
}
