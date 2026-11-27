package org.acme.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.acme.model.Boleto;
import org.acme.model.StatusPagamento;

public interface BoletoService {

    void update(Long id, Boleto boleto);

    void delete(Long id);

    Boleto findById(Long id);

    List<Boleto> findByCodigoPg(String codigoPg);

    List<Boleto> findByCodigoBarras(String codigoBarras);

    List<Boleto> findByValor(BigDecimal valor);

    List<Boleto> findByData(LocalDateTime data);

    List<Boleto> findByStatusPg(StatusPagamento statusPg);

    List<Boleto> findByPedido(Long pedidoId);

    List<Boleto> findAll();
}
