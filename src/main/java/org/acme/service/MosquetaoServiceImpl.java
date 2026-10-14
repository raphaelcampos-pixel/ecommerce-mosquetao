package org.acme.service;

import java.util.List;

import org.acme.model.Mosquetao;
import org.acme.repository.MosquetaoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class MosquetaoServiceImpl implements MosquetaoService {

    @Inject
    MosquetaoRepository repository;

    @Override
    @Transactional
    public Mosquetao create(Mosquetao mosquetao) {
        repository.persist(mosquetao);
        return mosquetao;
    }

    @Override
    @Transactional
    public void update(Long id, Mosquetao mosquetao) {
        Mosquetao mosquetaoNovo = repository.findById(id);
        if (mosquetaoNovo == null)
            throw new RuntimeException(
                    "O mosquetao nao pode ser atualizado.\nTente a pesquisa outra vez para 'atualizar' o item.");
        mosquetaoNovo.setNome(mosquetao.getNome());
        mosquetaoNovo.setMarca(mosquetao.getMarca());
        mosquetaoNovo.setFornecedor(mosquetao.getFornecedor());
        mosquetaoNovo.setNorma(mosquetao.getNorma());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repository.deleteById(id))
            throw new NotFoundException(
                    "O mosquetao nao pode ser deletado.\nTente a pesquisa outra vez para 'deletar' o item.");
    }

    @Override
    public Mosquetao findById(Long id) {
        Mosquetao mosquetao = repository.findById(id);
        if (mosquetao == null)
            throw new NotFoundException(
                    "O mosquetao nao pode ser encontrado.\nTente a pesquisa outra vez para buscar o 'id' do item.");
        return mosquetao;
    }

    @Override
    public List<Mosquetao> findByNome(String nome) {
        return repository.findByNome(nome);
    }

    @Override
    public List<Mosquetao> findAll() {
        return repository.listAll();
    }

    @Override
    public List<Mosquetao> findByFormato(Integer formato) {
        if (formato == null)
            throw new NotFoundException(
                    "O mosquetao nao pode ser encontrado.\nTente a pesquisa outra vez para filtrar pelo atributo 'formato'");
        return repository.list("formato", formato);
    }

    @Override
    public List<Mosquetao> findByTravaDeSeguranca(Integer travaSeguranca) {
        if (travaSeguranca == null)
            throw new NotFoundException(
                    "O mosquetao nao pode ser encontrado.\nTente a pesquisa outra vez para filtrar pelo atributo 'travaSeguranca'");
        return repository.list("travaSeguranca", travaSeguranca);
    }

    @Override
    public List<Mosquetao> findByGatilho(Integer gatilho) {
        if (gatilho == null)
            throw new NotFoundException(
                    "O mosquetao nao pode ser encontrado.\nTente a pesquisa outra vez para filtrar pelo atributo 'gatilho'");
        return repository.list("gatilho", gatilho);

    }

    @Override
    public List<Mosquetao> findByMarca(Integer marca) {
        if (marca == null)
            throw new NotFoundException(
                    "O mosquetao nao pode ser encontrado.\nTente a pesquisa outra vez para filtrar pelo atributo 'marca'");
        return repository.list("marca", marca);
    }

    @Override
    public List<Mosquetao> findByNorma(Integer norma) {
        if (norma == null)
            throw new NotFoundException(
                    "O mosquetao nao pode ser encontrado.\nTente a pesquisa outra vez para filtrar pelo atributo 'norma'");
        return repository.list("norma", norma);
    }

    @Override
    public List<Mosquetao> findByFornecedor(Integer fornecedor) {
        if (fornecedor == null)
            throw new NotFoundException(
                    "O mosquetao nao pode ser encontrado.\nTente a pesquisa outra vez para filtrar pelo atributo 'fornecedor");
        return repository.list("fornecedor", fornecedor);
    }
}
