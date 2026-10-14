package org.acme.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonFormat.Shape;

import jakarta.ws.rs.BadRequestException;

@JsonFormat (shape = Shape.OBJECT)
public enum Material {
    ALUMINIO(1, "Aluminio"),
    ACO(2, "Aco"),
    ZINCO(3, "Zinco"),
    COMBINADO(4, "Combinado");

    private final int id;
    private final String label;

    Material(int id, String label){
        this.id = id;
        this.label = label;
    }

    public int getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    public static Material valueOf(int id) {
        for (Material material : Material.values()) {
            if(material.getId() == id)
                return material;
        }
        throw new BadRequestException("Material indisponivel: " + id);
    }
}
