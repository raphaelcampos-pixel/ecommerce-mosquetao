package org.acme.service;

import java.math.BigDecimal;
import java.util.List;

import org.acme.model.Gatilho;
import org.acme.repository.GatilhoRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class GatilhoServiceImpl implements GatilhoService {

    @Inject
    GatilhoRepository repository;

    @Override
    @Transactional
    public Gatilho create(Gatilho gatilho) {
        repository.persist(gatilho);
        return gatilho;
    }

    @Override
    @Transactional
    public void update(Long id, Gatilho gatilho) {
        Gatilho gatilhoNovo = repository.findById(id);
        if (gatilhoNovo == null)
            throw new RuntimeException(
                    "O gatilho nao pode ser atualizado.\nTente a pesquisa outra vez para 'atualizar'.");
        gatilhoNovo.setId(gatilho.getId());
        gatilhoNovo.setNome(gatilho.getNome());
        gatilhoNovo.setEspessuraGatilho(gatilho.getEspessuraGatilho());
        gatilhoNovo.setTipoAbertura(gatilho.getTipoAbertura());
        gatilhoNovo.setCargaRuptura(gatilho.getCargaRuptura());
        gatilhoNovo.setPrazoDeValidade(gatilho.getPrazoDeValidade());
        gatilhoNovo.setPeso(gatilho.getPeso());
        gatilhoNovo.setPreco(gatilho.getPreco());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repository.deleteById(id))
            throw new NotFoundException("O gatilho nao pode ser deletado.\nTente a pesquisa outra vez para 'deletar'.");
    }

    @Override
    public Gatilho findById(Long id) {
        Gatilho gatilho = repository.findById(id);
        if (gatilho == null)
            throw new NotFoundException(
                    "O gatilho nao pode ser encontrado.\nTente a pesquisa outra vez para buscar o 'id'.");
        return gatilho;
    }

    @Override
    public List<Gatilho> findByNome(String nome) {
        return repository.findByNome(nome);
    }

    @Override
    public List<Gatilho> findByEspessuraGatilho(Double espessuraGatilho) {
        return repository.findByEspessuraGatilho(espessuraGatilho);
    }

    @Override
    public List<Gatilho> findByTipoAbertura(String tipoAbertura) {
        return repository.findByTipoAbertura(tipoAbertura);
    }

    @Override
    public List<Gatilho> findByCargaDeRuptura(Long cargaDeRuptura) {
        return repository.findByCargaDeRuptura(cargaDeRuptura);
    }

    @Override
    public List<Gatilho> findByPrazoDeValidade(Long prazoDeValidade) {
        return repository.findByPrazoDeValidade(prazoDeValidade);
    }

    @Override
    public List<Gatilho> findByPeso(Double peso) {
        return repository.findByPeso(peso);
    }

    @Override
    public List<Gatilho> findByPreco(BigDecimal preco) {
        return repository.findByPreco(preco);
    }

    @Override
    public List<Gatilho> findAll() {
        return repository.listAll();
    }
}
