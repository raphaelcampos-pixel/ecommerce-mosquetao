package org.acme.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.acme.model.Boleto;
import org.acme.model.StatusPagamento;

public interface BoletoService {
    Boleto create(Boleto boleto);
    void update(Long id, Boleto boleto);
    void delete(Long id);
    Boleto findById(Long id);
    List<Boleto> findByCodigo(String codigo);
    List<Boleto> findByCodigoBarras(String codigoBarras);
    List<Boleto> findByValor(BigDecimal valor);
    List<Boleto> findByDataPg(LocalDateTime dataPg);
    List<Boleto> findByStatusPg(StatusPagamento statusPg);
    List<Boleto> findAll();
}
