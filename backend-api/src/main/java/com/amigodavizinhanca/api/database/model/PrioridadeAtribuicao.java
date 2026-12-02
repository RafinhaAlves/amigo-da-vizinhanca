package com.amigodavizinhanca.api.database.model;

public enum PrioridadeAtribuicao {
    BAIXA("Baixa"),
    MEDIA("Média"),
    ALTA("Alta");

    private final String descricao;

    PrioridadeAtribuicao(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}