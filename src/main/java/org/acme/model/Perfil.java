package org.acme.model;

import com.fasterxml.jackson.annotation.JsonCreator;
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

    public static Perfil fromPath(String valor) {
        if (valor != null && valor.matches("[0-9]+")) {
            return valueOf(Integer.parseInt(valor));
        }
        return fromJson(valor);
    }

    @JsonCreator
    public static Perfil fromJson(Object valor) {
        if (valor instanceof java.util.Map<?, ?> mapa) {
            Object id = mapa.get("id");
            if (id instanceof Number numero) {
                return valueOf(numero.intValue());
            }
            Object label = mapa.get("label");
            if (label != null) {
                return fromText(label.toString());
            }
        }
        if (valor instanceof Number numero) {
            return valueOf(numero.intValue());
        }
        return fromText(String.valueOf(valor));
    }

    private static Perfil fromText(String texto) {
        for (Perfil perfil : Perfil.values()) {
            if (perfil.name().equalsIgnoreCase(texto) || perfil.label.equalsIgnoreCase(texto)) {
                return perfil;
            }
        }
        throw new BadRequestException("Perfil indisponivel: " + texto);
    }
}
