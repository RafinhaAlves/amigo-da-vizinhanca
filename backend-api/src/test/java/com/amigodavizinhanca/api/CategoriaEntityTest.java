package com.amigodavizinhanca.api;

import com.amigodavizinhanca.api.database.model.CategoriaEntity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CategoriaEntityTest {

    @Test
    void categoriaEntity_shouldMapAllFields() {
        CategoriaEntity entity = CategoriaEntity.builder()
            .idCategoria(1)
            .nome("Iluminação Pública")
            .descricao("Postes apagados...")
            .build();
        assertEquals("Iluminação Pública", entity.getNome());
        assertEquals("Postes apagados...", entity.getDescricao());
        assertEquals(1, entity.getIdCategoria());
    }
}