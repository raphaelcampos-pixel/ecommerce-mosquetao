package org.acme.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

@Entity 
public class Gatilho extends Componente {
    @Column (name = "espessura_gatilho", nullable = false)
    protected Double espessuraGatilho;
    @Column(name = "tipo_abertura")
    protected String tipoAbertura;
    
    public Double getEspessuraGatilho() {
        return espessuraGatilho;
    }

    public void setEspessuraGatilho(Double espessuraGatilho) {
        this.espessuraGatilho = espessuraGatilho;
    }

    public String getTipoAbertura() {
        return tipoAbertura;
    }

    public void setTipoAbertura(String tipoAbertura) {
        this.tipoAbertura = tipoAbertura;
    }
}
