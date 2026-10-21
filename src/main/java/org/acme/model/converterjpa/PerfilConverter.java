package org.acme.model.converterjpa;

import org.acme.model.Perfil;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class PerfilConverter implements AttributeConverter<Perfil, Integer>{

    @Override
    public Integer convertToDatabaseColumn(Perfil perfil) {
        if(perfil == null)
            throw new IllegalArgumentException("Preencha o campo corretamente");
        return perfil.getId();
    }
    
    @Override
    public Perfil convertToEntityAttribute(Integer id) {
        if(id == null)
            throw new IllegalArgumentException("Preencha o campo corretamente");
        return Perfil.valueOf(id);
    }
}
