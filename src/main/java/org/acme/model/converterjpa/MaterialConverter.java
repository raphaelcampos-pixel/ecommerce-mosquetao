package org.acme.model.converterjpa;

import org.acme.model.Material;
import jakarta.persistence.AttributeConverter;

public class MaterialConverter implements AttributeConverter<Material, Integer>{

    @Override
    public Integer convertToDatabaseColumn(Material material) {
        if(material == null)
            return null;
        return material.getId();
    }
    
    @Override
    public Material convertToEntityAttribute(Integer id) {
        if(id == null)
            return null;
         return Material.valueOf(id);   
    }
}
