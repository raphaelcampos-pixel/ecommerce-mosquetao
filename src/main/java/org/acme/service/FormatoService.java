package org.acme.service;

import java.math.BigDecimal;
import java.util.List;

import org.acme.model.Formato;

public interface FormatoService {
    Formato create(Formato formato);
    void update(Long id, Formato formato);
    void delete(Long id);
    Formato findById(Long id);
    List<Formato> findByNome(String nome);
    List<Formato> findByGeometria(String geometria);
    List<Formato> findByCargaDeRuptura(Long cargaDeRuptura);
    List<Formato> findByPrazoDeValidade(Long prazoDeValidade);
    List<Formato> findByPeso(Double peso);
    List<Formato> findByPreco(BigDecimal preco);
    List<Formato> findAll();
}
