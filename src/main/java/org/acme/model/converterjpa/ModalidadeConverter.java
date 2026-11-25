package org.acme.model.converterjpa;

import org.acme.model.Modalidade;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ModalidadeConverter implements AttributeConverter<Modalidade, Integer> {

    @Override
    public Integer convertToDatabaseColumn(Modalidade modalidade) {
        if(modalidade == null)
            throw new IllegalArgumentException("Preencha o campo corretamente.");
        return modalidade.getId();
    }
    
    @Override
    public Modalidade convertToEntityAttribute(Integer id) {
        if(id == null)
            throw new IllegalArgumentException("Preencha o campo corretamente.");
        return Modalidade.valueOf(id);
    }
}
