package org.acme.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonFormat.Shape;

import jakarta.ws.rs.BadRequestException;

@JsonFormat(shape = Shape.OBJECT)
public enum StatusPagamento {
    APROVADO(1, "Aprovado"),
    NEGADO(2, "Negado"),
    PENDENTE(3, "Pendente"),
    VENCIDO(4, "Vencido");

    private final int id;
    private final String label;

    StatusPagamento(int id, String label) {
        this.id = id;
        this.label = label;
    }

    public int getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }
    
    public static StatusPagamento valueOf(int id){
        for (StatusPagamento statusPg : StatusPagamento.values()) {
            if(statusPg.getId() == id)
                return statusPg;
        }
        throw new BadRequestException("Pagamento indefinido: " + id);
    }
}
