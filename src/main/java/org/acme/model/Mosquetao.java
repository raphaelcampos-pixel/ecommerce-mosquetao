package org.acme.model;

import org.acme.model.converterjpa.MaterialConverter;

import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Mosquetao extends DefaultEntity {

    public Mosquetao(String nome, Formato formato, TravaSeguranca travaSeguranca, Gatilho gatilho, Marca marca,
            Norma norma, Fornecedor fornecedor, Material material, Modalidade modalidade) {
        this.nome = nome;
        this.formato = formato;
        this.travaSeguranca = travaSeguranca;
        this.gatilho = gatilho;
        this.material = material;
        this.modalidade = modalidade;
    }

    public Mosquetao() {

    }

    private String nome;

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

    @Convert(converter = MaterialConverter.class)
    private Material material;

    @Convert(converter = MaterialConverter.class)
    private Modalidade modalidade;

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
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

    @Override
    public String toString() {
        return super.toString() + "Nome: " + getNome()
                + "\nFormato: " + getFormato()
                + "\nTravaSeguranca: " + getTravaSeguranca()
                + "\nGatilho: " + getGatilho()
                + "\nMarca: " + getMarca()
                + "\nNorma:  " + getNorma()
                + "\nFornecedor: " + getFornecedor();
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = super.hashCode();
        result = prime * result + ((nome == null) ? 0 : nome.hashCode());
        result = prime * result + ((formato == null) ? 0 : formato.hashCode());
        result = prime * result + ((travaSeguranca == null) ? 0 : travaSeguranca.hashCode());
        result = prime * result + ((gatilho == null) ? 0 : gatilho.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (!super.equals(obj))
            return false;
        if (getClass() != obj.getClass())
            return false;
        Mosquetao other = (Mosquetao) obj;
        if (nome == null) {
            if (other.nome != null)
                return false;
        } else if (!nome.equals(other.nome))
            return false;
        if (formato == null) {
            if (other.formato != null)
                return false;
        } else if (!formato.equals(other.formato))
            return false;
        if (travaSeguranca == null) {
            if (other.travaSeguranca != null)
                return false;
        } else if (!travaSeguranca.equals(other.travaSeguranca))
            return false;
        if (gatilho == null) {
            if (other.gatilho != null)
                return false;
        } else if (!gatilho.equals(other.gatilho))
            return false;
        return true;
    }
}
