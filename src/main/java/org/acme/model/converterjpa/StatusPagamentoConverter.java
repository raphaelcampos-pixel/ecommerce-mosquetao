package org.acme.model.converterjpa;

import org.acme.model.StatusPagamento;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter (autoApply = true)
public class StatusPagamentoConverter implements AttributeConverter<StatusPagamento, Integer>{

    @Override
    public Integer convertToDatabaseColumn(StatusPagamento statusPg) {
       if(statusPg == null)
            throw new IllegalArgumentException("Preencha o campo corretamente.");
        return statusPg.getId();
    }

    @Override
    public StatusPagamento convertToEntityAttribute(Integer id) {
       if(id == null)
            throw new IllegalArgumentException("Preencha o campo corretamente.");
        return StatusPagamento.valueOf(id);
    }
}
