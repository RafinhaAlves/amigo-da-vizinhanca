package com.amigodavizinhanca.api.database.model;

public enum StatusEquipe {
    ATIVA("Ativa"),
    INATIVA("Inativa");

    private final String descricao;

    StatusEquipe(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}