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

    @Override
    public String toString() {
        return super.toString() + "\nEspessuraGatilho: " + getEspessuraGatilho()
                                + "\nTipoAbertura: " + getTipoAbertura();
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = super.hashCode();
        result = prime * result + ((espessuraGatilho == null) ? 0 : espessuraGatilho.hashCode());
        result = prime * result + ((tipoAbertura == null) ? 0 : tipoAbertura.hashCode());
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
        Gatilho other = (Gatilho) obj;
        if (espessuraGatilho == null) {
            if (other.espessuraGatilho != null)
                return false;
        } else if (!espessuraGatilho.equals(other.espessuraGatilho))
            return false;
        if (tipoAbertura == null) {
            if (other.tipoAbertura != null)
                return false;
        } else if (!tipoAbertura.equals(other.tipoAbertura))
            return false;
        return true;
    }
}
