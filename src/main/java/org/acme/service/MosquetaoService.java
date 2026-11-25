package org.acme.service;

import java.util.List;

import org.acme.model.Material;
import org.acme.model.Modalidade;
import org.acme.model.Mosquetao;

public interface MosquetaoService {
    Mosquetao create(Mosquetao mosquetao); 
    void update(Long id, Mosquetao mosquetao);
    void delete(Long id);
    Mosquetao findById(Long id);
    List<Mosquetao> findByNome(String nome);
    List<Mosquetao> findByFormatoId(Long formatoId);
    List<Mosquetao> findByFormato(String formato);
    List<Mosquetao> findByTravaSegurancaId(Long travaSegurancaId);
    List<Mosquetao> findByTravaSeguranca(String travaSeguranca);
    List<Mosquetao> findByGatilhoId(Long gatilhoId);
    List<Mosquetao> findByGatilho(String gatilho);
    List<Mosquetao> findByMarcaId(Long marcaId);
    List<Mosquetao> findByMarca(String marca);
    List<Mosquetao> findByNormaId(Long normaId);
    List<Mosquetao> findByNorma(String norma);
    List<Mosquetao> findByFornecedorId(Long fornecedorId);
    List<Mosquetao> findByFornecedor(String fornecedor);
    List<Mosquetao> findByMaterial(Material material);
    List<Mosquetao> findByModalidade(Modalidade modalidade);
    List<Mosquetao> findAll();
}
