package com.amigodavizinhanca.api.database.converter;

import com.amigodavizinhanca.api.database.model.PrioridadeAtribuicao;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class PrioridadeAtribuicaoConverter implements AttributeConverter<PrioridadeAtribuicao, String> {

    @Override
    public String convertToDatabaseColumn(PrioridadeAtribuicao prioridade) {
        return prioridade == null ? null : prioridade.getDescricao();
    }

    @Override
    public PrioridadeAtribuicao convertToEntityAttribute(String value) {
        if (value == null) {
            return null;
        }

        for (PrioridadeAtribuicao prioridade : PrioridadeAtribuicao.values()) {
            if (prioridade.getDescricao().equals(value)) {
                return prioridade;
            }
        }
        throw new IllegalArgumentException("Prioridade desconhecida no banco: " + value);
    }
}
