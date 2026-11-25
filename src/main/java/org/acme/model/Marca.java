package org.acme.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

@Entity 
public class Marca extends DefaultEntity {
    @Column (name = "nome", nullable = false)
    private String nome;

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }
}
