package com.amigodavizinhanca.api;

import com.amigodavizinhanca.api.database.model.OcorrenciaEntity;
import com.amigodavizinhanca.api.database.model.StatusOcorrencia;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class OcorrenciaEntityTest {

    @Test
    void ocorrenciaEntity_shouldMapAllFieldsIncludingRelationships() {
        LocalDateTime now = LocalDateTime.now();

        OcorrenciaEntity entity = OcorrenciaEntity.builder()
            .idOcorrencia(1)
            .titulo("Teste de Ocorrência")
            .descricao("Descrição detalhada da ocorrência")
            .enderecoProblema("Rua Teste, 123")
            .dataRegistro(now)
            .status(StatusOcorrencia.PENDENTE)
            .solucaoDescricao("Solução aplicada")
            .conclusaoData(now.plusDays(1))
            .build();

        assertEquals(1, entity.getIdOcorrencia());
        assertEquals("Teste de Ocorrência", entity.getTitulo());
        assertEquals("Descrição detalhada da ocorrência", entity.getDescricao());
        assertEquals("Rua Teste, 123", entity.getEnderecoProblema());
        assertEquals(now, entity.getDataRegistro());
        assertEquals(StatusOcorrencia.PENDENTE, entity.getStatus());
        assertEquals("Solução aplicada", entity.getSolucaoDescricao());
        assertEquals(now.plusDays(1), entity.getConclusaoData());
    }

    @Test
    void ocorrenciaEntity_shouldSupportAllStatusValues() {
        OcorrenciaEntity pendente = OcorrenciaEntity.builder().status(StatusOcorrencia.PENDENTE).build();
        OcorrenciaEntity emAndamento = OcorrenciaEntity.builder().status(StatusOcorrencia.EM_ANDAMENTO).build();
        OcorrenciaEntity concluido = OcorrenciaEntity.builder().status(StatusOcorrencia.CONCLUIDO).build();
        OcorrenciaEntity cancelado = OcorrenciaEntity.builder().status(StatusOcorrencia.CANCELADO).build();

        assertEquals(StatusOcorrencia.PENDENTE, pendente.getStatus());
        assertEquals(StatusOcorrencia.EM_ANDAMENTO, emAndamento.getStatus());
        assertEquals(StatusOcorrencia.CONCLUIDO, concluido.getStatus());
        assertEquals(StatusOcorrencia.CANCELADO, cancelado.getStatus());
    }
}