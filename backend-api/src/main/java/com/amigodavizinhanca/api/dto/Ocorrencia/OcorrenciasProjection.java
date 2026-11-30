package com.amigodavizinhanca.api.dto.Ocorrencia;


import java.time.LocalDateTime;

public interface OcorrenciasProjection {
    Integer getIdOcorrencia();
    String getTitulo();
    String getNomeCategoria();
    String getNomeMorador();
    String getDescricao();
    LocalDateTime dataRegistro();
    String getStatus();
    String getEnderecoProblema();
}
