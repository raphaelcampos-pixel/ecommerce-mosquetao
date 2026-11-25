package org.acme.service;

import java.math.BigDecimal;
import java.util.List;

import org.acme.model.Gatilho;

public interface GatilhoService {
    Gatilho create(Gatilho gatilho);
    void update(Long id, Gatilho gatilho);
    void delete(Long id);
    Gatilho findById(Long id);
    List<Gatilho> findByNome(String nome);
    List<Gatilho> findByEspessuraGatilho(Double espessuraGatilho);
    List<Gatilho> findByTipoAbertura(String tipoAbertura);
    List<Gatilho> findByCargaDeRuptura(Long cargaDeRuptura);
    List<Gatilho> findByPrazoDeValidade(Long prazoDeValidade);
    List<Gatilho> findByPeso(Double peso);
    List<Gatilho> findByPreco(BigDecimal preco);
    List<Gatilho> findAll();
}
