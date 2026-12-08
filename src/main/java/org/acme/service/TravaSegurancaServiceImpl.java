package org.acme.service;

import java.math.BigDecimal;
import java.util.List;

import org.acme.model.TravaSeguranca;
import org.acme.repository.TravaSegurancaRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class TravaSegurancaServiceImpl implements TravaSegurancaService {

    @Inject
    TravaSegurancaRepository repository;

    @Override
    @Transactional
    public TravaSeguranca create(TravaSeguranca travaSeguranca) {
        repository.persist(travaSeguranca);
        return travaSeguranca;
    }

    @Override
    @Transactional
    public void update(Long id, TravaSeguranca travaSeguranca) {
        TravaSeguranca travaSegurancaNovo = repository.findById(id);
        if (travaSegurancaNovo == null)
            throw new NotFoundException(
                    "A trava-seguranca nao pode ser atualizada.\nTente a pesquisa outra vez para 'atualizar'.");
        travaSegurancaNovo.setNome(travaSeguranca.getNome());
        travaSegurancaNovo.setNumeroPassos(travaSeguranca.getNumeroPassos());
        travaSegurancaNovo.setCargaRuptura(travaSeguranca.getCargaRuptura());
        travaSegurancaNovo.setPrazoDeValidade(travaSeguranca.getPrazoDeValidade());
        travaSegurancaNovo.setPeso(travaSeguranca.getPeso());
        travaSegurancaNovo.setPreco(travaSeguranca.getPreco());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repository.deleteById(id))
            throw new NotFoundException(
                    "A trava-seguranca nao pode ser deletada.\nTente a pesquisa outra vez para 'deletar'.");
    }

    @Override
    public TravaSeguranca findById(Long id) {
        TravaSeguranca travaSeguranca = repository.findById(id);
        if (travaSeguranca == null)
            throw new NotFoundException(
                    "A trava-seguranca nao pode ser encontrada.\nTente a pesquisa outra vez para buscar o 'id'.");
        return travaSeguranca;
    }

    @Override
    public List<TravaSeguranca> findByNome(String nomeTravaSeguranca) {
        return repository.findByNome(nomeTravaSeguranca);
    }

    @Override
    public List<TravaSeguranca> findByNumeroPassos(Integer numeroPassos) {
        return repository.findByNumeroPassos(numeroPassos);
    }

    @Override
    public List<TravaSeguranca> findByCargaDeRuptura(Long cargaDeRuptura) {
        return repository.findByCargaDeRuptura(cargaDeRuptura);
    }

    @Override
    public List<TravaSeguranca> findByPrazoDeValidade(Long prazoDeValidade) {
        return repository.findByPrazoDeValidade(prazoDeValidade);
    }

    @Override
    public List<TravaSeguranca> findByPeso(Double peso) {
        return repository.findByPeso(peso);
    }

    @Override
    public List<TravaSeguranca> findByPreco(BigDecimal preco) {
        return repository.findByPreco(preco);
    }

    @Override
    public List<TravaSeguranca> findAll() {
        return repository.listAll();
    }

}
