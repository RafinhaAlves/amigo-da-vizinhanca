package com.amigodavizinhanca.api.database.converter;

import com.amigodavizinhanca.api.database.model.StatusEquipe;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class StatusEquipeConverter implements AttributeConverter<StatusEquipe, String> {

    @Override
    public String convertToDatabaseColumn(StatusEquipe status) {
        return status == null ? null : status.getDescricao();
    }

    @Override
    public StatusEquipe convertToEntityAttribute(String value) {
        if (value == null) {
            return null;
        }

        for (StatusEquipe status : StatusEquipe.values()) {
            if (status.getDescricao().equals(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Status de equipe desconhecido no banco: " + value);
    }
}
