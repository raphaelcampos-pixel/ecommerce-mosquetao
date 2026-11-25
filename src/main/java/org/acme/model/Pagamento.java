package org.acme.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;

@Entity
@Inheritance(strategy = jakarta.persistence.InheritanceType.JOINED)
public abstract class Pagamento {
    @Column(name = "codigo_pagamento", nullable = false)
    private String codigoPg;
    @Column(name = "valor_pagamento", nullable = false)
    private BigDecimal valor;
    @Column(name = "data_pagamento", nullable = false)
    private LocalDateTime data;
    @Column(name = "status_pagamento", nullable = false)
    private StatusPagamento statusPg;

    public String getCodigoPg() {
        return codigoPg;
    }

    public void setCodigoPg(String codigoPg) {
        this.codigoPg = codigoPg;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public LocalDateTime getData() {
        return data;
    }

    public void setData(LocalDateTime data) {
        this.data = data;
    }

    public StatusPagamento getStatusPg() {
        return statusPg;
    }

    public void setStatusPg(StatusPagamento statusPg) {
        this.statusPg = statusPg;
    }
}
