package com.amigodavizinhanca.api.database.converter;

import com.amigodavizinhanca.api.database.model.StatusOcorrencia;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class StatusOcorrenciaConverter implements AttributeConverter<StatusOcorrencia, String> {

    @Override
    public String convertToDatabaseColumn(StatusOcorrencia status) {
        return status == null ? null : status.getDescricao();
    }

    @Override
    public StatusOcorrencia convertToEntityAttribute(String value) {
        if (value == null) {
            return null;
        }

        for (StatusOcorrencia status : StatusOcorrencia.values()) {
            if (status.getDescricao().equals(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Status de ocorrência desconhecido no banco: " + value);
    }
}
