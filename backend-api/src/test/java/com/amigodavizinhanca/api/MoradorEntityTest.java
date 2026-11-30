package com.amigodavizinhanca.api;

import com.amigodavizinhanca.api.database.model.MoradorEntity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MoradorEntityTest {

    @Test
    void moradorEntity_shouldMapAllFieldsIncludingAddress() {
        MoradorEntity entity = MoradorEntity.builder()
            .nome("Test User")
            .email("test@email.com")
            .telefone("81999999999")
            .cep("50000-000")
            .municipio("Recife")
            .logradouro("Rua")
            .rua("Rua Teste")
            .numero("123")
            .complemento("Apto 1")
            .senha("Senha@1234")
            .build();
        assertEquals("50000-000", entity.getCep());
        assertEquals("Apto 1", entity.getComplemento());
        assertEquals("Recife", entity.getMunicipio());
        assertEquals("Rua", entity.getLogradouro());
        assertEquals("Rua Teste", entity.getRua());
        assertEquals("123", entity.getNumero());
        assertEquals("81999999999", entity.getTelefone());
        assertEquals("test@email.com", entity.getEmail());
        assertEquals("Test User", entity.getNome());
        assertEquals("Senha@1234", entity.getSenha());
    }
}