package org.acme.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

@Entity 
public  class TravaSeguranca extends Componente {
    @Column (name = "numero_passos", nullable = false)
    protected Integer numeroPassos;

    public Integer getNumeroPassos() {
        return numeroPassos;
    }

    public void setNumeroPassos(Integer numeroPassos) {
        this.numeroPassos = numeroPassos;
    }
}
