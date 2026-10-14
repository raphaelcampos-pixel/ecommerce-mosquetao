package org.acme.service;

import java.util.List;

import org.acme.model.Mosquetao;
// import org.hibernate.cache.spi.support.AbstractReadWriteAccess.Item;

public interface MosquetaoService {
    Mosquetao create(Mosquetao mosquetao); 
    void update(Long id, Mosquetao mosquetao);
    void delete(Long id);
    Mosquetao findById(Long id);
    List<Mosquetao>findByNome(String nome);
    List<Mosquetao>findByFormato(Integer formatoId);
    List<Mosquetao>findByTravaDeSeguranca(Integer travaSegurancaId);
    List<Mosquetao>findByGatilho(Integer gatilhoId);
    List<Mosquetao>findByMarca(Integer marcaId);
    List<Mosquetao>findByNorma(Integer normaId);
    List<Mosquetao>findByFornecedor(Integer fornecedorId);
    List<Mosquetao>findAll();
}
