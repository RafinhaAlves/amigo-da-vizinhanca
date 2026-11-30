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
    private String titulo;
    private String nome;
    private String descricao;
    private LocalDateTime dataRegistro;
    private String status;
    private String enderecoProblema;
}
