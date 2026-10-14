package org.acme.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonFormat.Shape;

import jakarta.ws.rs.BadRequestException;

@JsonFormat (shape = Shape.OBJECT)
public enum Perfil {
    BASICO(1, "Basico"),
    TECNICO(2, "Tecnico"),
    ADMIN(3, "Administrador");

    private int id;
    private String label;

    Perfil(int id, String label) {
        this.id = id;
        this.label = label;
    }

    public int getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    public static Perfil valueOf(int id){
        for (Perfil perfil : Perfil.values()) {
            if(perfil.getId() == id)
                return perfil;
        }
        throw new BadRequestException("Perfil indisponivel" + id);
    }
}
