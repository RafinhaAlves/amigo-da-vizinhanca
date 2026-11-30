package com.amigodavizinhanca.api.dto.Ocorrencia;

import java.time.LocalDateTime;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class OcorrenciaResponse {
    private Integer idOcorrencia;
    private String titulo;
    private String descricao;
    private String enderecoProblema;
    private LocalDateTime dataRegistro;
    private String status;
    private String solucaoDescricao;
    private LocalDateTime conclusaoData;
    private Integer idMorador;
    private String nomeMorador;
    private Integer idCategoria;
    private String nomeCategoria;
}