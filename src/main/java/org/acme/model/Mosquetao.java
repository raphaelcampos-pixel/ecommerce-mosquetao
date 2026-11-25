package org.acme.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Mosquetao extends DefaultEntity {

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private BigDecimal preco;

    @ManyToOne
    @JoinColumn(name = "Formato")
    private Formato formato;
    
    @ManyToOne
    @JoinColumn(name = "TravaSeguranca")
    private TravaSeguranca travaSeguranca;
    
    @ManyToOne
    @JoinColumn(name = "Gatilho")
    private Gatilho gatilho;

    @ManyToOne
    @JoinColumn(name = "Marca")
    private Marca marca;
    
    @ManyToOne
    @JoinColumn(name = "Norma")
    private Norma norma;

    @ManyToOne
    @JoinColumn(name = "Fornecedor")
    private Fornecedor fornecedor;
    
    private Material material;
    
    private Modalidade modalidade;
    
    public String getNome() {
        return nome;
    }
    
    public void setNome(String nome) {
        this.nome = nome;
    }
    
    public BigDecimal getPreco() {
        return preco;
    }

    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }

    public Formato getFormato() {
        return formato;
    }

    public void setFormato(Formato formato) {
        this.formato = formato;
    }

    public TravaSeguranca getTravaSeguranca() {
        return travaSeguranca;
    }

    public void setTravaSeguranca(TravaSeguranca travaSeguranca) {
        this.travaSeguranca = travaSeguranca;
    }

    public Gatilho getGatilho() {
        return gatilho;
    }

    public void setGatilho(Gatilho gatilho) {
        this.gatilho = gatilho;
    }

    public Marca getMarca() {
        return marca;
    }

    public void setMarca(Marca marca) {
        this.marca = marca;
    }

    public Norma getNorma() {
        return norma;
    }

    public void setNorma(Norma norma) {
        this.norma = norma;
    }

    public Fornecedor getFornecedor() {
        return fornecedor;
    }

    public void setFornecedor(Fornecedor fornecedor) {
        this.fornecedor = fornecedor;
    }

    public Material getMaterial() {
        return material;
    }

    public void setMaterial(Material material) {
        this.material = material;
    }

    public Modalidade getModalidade() {
        return modalidade;
    }

    public void setModalidade(Modalidade modalidade) {
        this.modalidade = modalidade;
    }
}
