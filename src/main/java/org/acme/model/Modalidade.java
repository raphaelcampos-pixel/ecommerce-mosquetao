package org.acme.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonFormat.Shape;

import jakarta.ws.rs.BadRequestException;

@JsonFormat (shape = Shape.OBJECT)
public enum Modalidade {
    ALPINISMO(1, "Alpinismo"),
    ESCALADA_ESPORTIVA(2, "Escalada Esportiva"),
    RAPEL(3, "Rapel"); 

    private int id;
    private String label;

    Modalidade(int id, String label){
        this.id = id;
        this.label = label;
    }

    public int getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    public static Modalidade valueOf(int id){
        for (Modalidade modalidade : Modalidade.values()) {
            if(modalidade.getId() == id)
                return modalidade;
        }
        throw new BadRequestException("Modalidade indisponivel: " + id);
    }
}
