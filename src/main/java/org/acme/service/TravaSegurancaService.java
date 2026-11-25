package org.acme.service;

import java.math.BigDecimal;
import java.util.List;

import org.acme.model.TravaSeguranca;

public interface TravaSegurancaService {
    TravaSeguranca create(TravaSeguranca travaSeguranca);
    void update(Long id, TravaSeguranca travaSeguranca);
    void delete(Long id);
    TravaSeguranca findById(Long id);
    List<TravaSeguranca> findByNome(String nome);
    List<TravaSeguranca> findByNumeroPassos(Integer numeroPassos);
    List<TravaSeguranca> findByCargaDeRuptura(Long cargaDeRuptura);
    List<TravaSeguranca> findByPrazoDeValidade(Long prazoDeValidade);
    List<TravaSeguranca> findByPeso(Double peso);
    List<TravaSeguranca> findByPreco(BigDecimal preco);
    List<TravaSeguranca> findAll();
}
