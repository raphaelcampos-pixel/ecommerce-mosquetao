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

    @Override
    public String toString() {
        return super.toString() + "\nNumeroPassos: " + getNumeroPassos();
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = super.hashCode();
        result = prime * result + ((numeroPassos == null) ? 0 : numeroPassos.hashCode());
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
        TravaSeguranca other = (TravaSeguranca) obj;
        if (numeroPassos == null) {
            if (other.numeroPassos != null)
                return false;
        } else if (!numeroPassos.equals(other.numeroPassos))
            return false;    
        return true;
    }

}
