package org.acme.service;

import java.math.BigDecimal;
import java.util.List;

import org.acme.model.Formato;
import org.acme.repository.FormatoRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class FormatoServiceImpl implements FormatoService {

    @Inject
    FormatoRepository repository;

    @Override
    @Transactional
    public Formato create(Formato formato) {
        repository.persist(formato);
        return formato;
    }

    @Override
    @Transactional
    public void update(Long id, Formato formato) {
        Formato formatoNovo = repository.findById(id);
        if (formatoNovo == null)
            throw new NotFoundException(
                    "O formato nao pode ser atualizado.\nTente a pesquisa outra vez para 'atualizar'.");
        formatoNovo.setNome(formato.getNome());
        formatoNovo.setGeometria(formato.getGeometria());
        formatoNovo.setCargaRuptura(formato.getCargaRuptura());
        formatoNovo.setPrazoDeValidade(formato.getPrazoDeValidade());
        formatoNovo.setPeso(formato.getPeso());
        formatoNovo.setPreco(formato.getPreco());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repository.deleteById(id))
            throw new NotFoundException("O formato nao pode ser deletado.\nTente a pesquisa outra vez para 'deletar'.");
    }

    @Override
    public Formato findById(Long id) {
        Formato formato = repository.findById(id);
        if (formato == null)
            throw new NotFoundException(
                    "O formato nao pode ser encontrado.\nTente a pesquisa outra vez para buscar o 'id'.");
        return formato;
    }

    @Override
    public List<Formato> findByNome(String nome) {
        return repository.findByNome(nome);
    }

    @Override
    public List<Formato> findByGeometria(String geometria) {
        return repository.findByGeometria(geometria);
    }

    @Override
    public List<Formato> findByCargaDeRuptura(Long cargaDeRuptura) {
        return repository.findByCargaDeRuptura(cargaDeRuptura);
    }

    @Override
    public List<Formato> findByPrazoDeValidade(Long prazoDeValidade) {
        return repository.findByPrazoDeValidade(prazoDeValidade);
    }

    @Override
    public List<Formato> findByPeso(Double peso) {
        return repository.findByPeso(peso);
    }

    @Override
    public List<Formato> findByPreco(BigDecimal preco) {
        return repository.findByPreco(preco);
    }

    @Override
    public List<Formato> findAll() {
        return repository.listAll();
    }
}
