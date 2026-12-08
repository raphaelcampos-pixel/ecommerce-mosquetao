package org.acme.service;

import java.util.List;

import org.acme.model.Material;
import org.acme.model.Modalidade;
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
        resolverVinculos(mosquetao);
        repository.persist(mosquetao);
        return mosquetao;
    }

    @Override
    @Transactional
    public void update(Long id, Mosquetao mosquetao) {
        Mosquetao mosquetaoNovo = repository.findById(id);
        if (mosquetaoNovo == null)
            throw new NotFoundException(
                    "O mosquetao nao pode ser atualizado.\nTente a pesquisa outra vez para 'atualizar' o item.");
        mosquetaoNovo.setNome(mosquetao.getNome());
        mosquetaoNovo.setPreco(mosquetao.getPreco());
        mosquetaoNovo.setFormato(repository.resolverReferencia(mosquetao.getFormato()));
        mosquetaoNovo.setTravaSeguranca(repository.resolverReferencia(mosquetao.getTravaSeguranca()));
        mosquetaoNovo.setGatilho(repository.resolverReferencia(mosquetao.getGatilho()));
        mosquetaoNovo.setMarca(repository.resolverReferencia(mosquetao.getMarca()));
        mosquetaoNovo.setNorma(repository.resolverReferencia(mosquetao.getNorma()));
        mosquetaoNovo.setFornecedor(repository.resolverReferencia(mosquetao.getFornecedor()));
        mosquetaoNovo.setMaterial(mosquetao.getMaterial());
        mosquetaoNovo.setModalidade(mosquetao.getModalidade());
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
    public List<Mosquetao> findByFormatoId(Long formatoId) {
        return repository.findByFormatoId(exigirIdRelacionado(formatoId));
    }
    
    @Override
    public List<Mosquetao> findByFormato(String formato) {
        return repository.findByFormato(formato);
    }
    
    @Override
    public List<Mosquetao> findByTravaSegurancaId(Long travaSegurancaId) {
        return repository.findByTravaSegurancaId(exigirIdRelacionado(travaSegurancaId));
    }
    
    @Override
    public List<Mosquetao> findByTravaSeguranca(String travaSeguranca) {
       return repository.findByTravaSeguranca(travaSeguranca);
    }
    
    @Override
    public List<Mosquetao> findByGatilhoId(Long gatilhoId) {
        return repository.findByGatilhoId(exigirIdRelacionado(gatilhoId));
    }
    
    @Override
    public List<Mosquetao> findByGatilho(String gatilho) {
        return repository.findByGatilho(gatilho);
    }
    
    @Override
    public List<Mosquetao> findByMarcaId(Long marcaId) {
        return repository.findByMarcaId(exigirIdRelacionado(marcaId));
    }
    
    @Override
    public List<Mosquetao> findByMarca(String marca) {
        return repository.findByMarca(marca);
    }
    
    @Override
    public List<Mosquetao> findByNormaId(Long normaId) {
        return repository.findByNormaId(exigirIdRelacionado(normaId));
    }
    
    @Override
    public List<Mosquetao> findByNorma(String norma) {
        return repository.findByNorma(norma);
    }
    
    @Override
    public List<Mosquetao> findByFornecedorId(Long fornecedorId) {
        return repository.findByFornecedorId(exigirIdRelacionado(fornecedorId));
    }
    
    @Override
    public List<Mosquetao> findByFornecedor(String fornecedor) {
        return repository.findByFornecedor(fornecedor);
    }

    @Override
    public List<Mosquetao> findByMaterial(Material material) {
        return repository.findByMaterial(material);
    }

    @Override
    public List<Mosquetao> findByModalidade(Modalidade modalidade) {
        return repository.findByModalidade(modalidade);
    }
    
    @Override
    public List<Mosquetao> findAll() {
        return repository.listAll();
    }

    private void resolverVinculos(Mosquetao mosquetao) {
        mosquetao.setFormato(repository.resolverReferencia(mosquetao.getFormato()));
        mosquetao.setTravaSeguranca(repository.resolverReferencia(mosquetao.getTravaSeguranca()));
        mosquetao.setGatilho(repository.resolverReferencia(mosquetao.getGatilho()));
        mosquetao.setMarca(repository.resolverReferencia(mosquetao.getMarca()));
        mosquetao.setNorma(repository.resolverReferencia(mosquetao.getNorma()));
        mosquetao.setFornecedor(repository.resolverReferencia(mosquetao.getFornecedor()));
    }

    private static Long exigirIdRelacionado(Long id) {
        if (id == null) {
            throw new NotFoundException("O identificador do filtro deve ser informado.");
        }
        return id;
    }
}
