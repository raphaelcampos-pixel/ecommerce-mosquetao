package org.acme.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

@Entity 
public class Norma extends DefaultEntity {
    @Column (name = "codigo", nullable = false)
    private String codigo;

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }
}
