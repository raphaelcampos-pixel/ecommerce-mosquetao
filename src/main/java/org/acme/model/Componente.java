package org.acme.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;

@Entity
@Inheritance(strategy = jakarta.persistence.InheritanceType.JOINED)
public abstract class Componente extends DefaultEntity {
    @Column(nullable = false)
    private String nome;
    @Column(name = "carga_ruptura")
    private Long cargaRuptura;
    @Column(name = "prazo_de_validade")
    private Long prazoDeValidade;
    private Double peso;
    private BigDecimal preco;

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Long getCargaRuptura() {
        return cargaRuptura;
    }

    public void setCargaRuptura(Long cargaRuptura) {
        this.cargaRuptura = cargaRuptura;
    }

    public Long getPrazoDeValidade() {
        return prazoDeValidade;
    }

    public void setPrazoDeValidade(Long prazoDeValidade) {
        this.prazoDeValidade = prazoDeValidade;
    }

    public Double getPeso() {
        return peso;
    }

    public void setPeso(Double peso) {
        this.peso = peso;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }
}