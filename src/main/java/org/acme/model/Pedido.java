package org.acme.model;

import java.math.BigDecimal;

import jakarta.persistence.Entity;

@Entity
public class Pedido {
    private String codigoPed;
    private Integer qtdTotal;
    private BigDecimal precoTotal;
    private Double frete;
    private Integer porcentagemFrete;

    public String getCodigoPed() {
        return codigoPed;
    }
    
    public void setCodigoPed(String codigoPed) {
        this.codigoPed = codigoPed;
    }

    public Integer getQtdTotal() {
        return qtdTotal;
    }

    public void setQtdTotal(Integer qtdTotal) {
        this.qtdTotal = qtdTotal;
    }

    public BigDecimal getPrecoTotal() {
        return precoTotal;
    }

    public void setPrecoTotal(BigDecimal precoTotal) {
        this.precoTotal = precoTotal;
    }
    
    public Double getFrete() {
        return frete;
    }
    
    public void setFrete(Double frete) {
        this.frete = frete;
    }
    
    public Integer getPorcentagemFrete() {
        return porcentagemFrete;
    }
    
    public void setPorcentagemFrete(Integer porcentagemFrete) {
        this.porcentagemFrete = porcentagemFrete;
    }
}
