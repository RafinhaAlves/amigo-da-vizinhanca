package com.amigodavizinhanca.api.dto.Ocorrencia;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
@Schema(description = "Dados da ocorrência retornados pela API")
public class OcorrenciaResponse {
    @Schema(description = "ID único da ocorrência", example = "1")
    private Integer idOcorrencia;

    @Schema(description = "Título da ocorrência", example = "Vazamento na cozinha")
    private String titulo;

    @Schema(description = "Descrição detalhada", example = "Vazamento na pia da cozinha")
    private String descricao;

    @Schema(description = "Endereço do problema", example = "Rua das Flores, 123")
    private String enderecoProblema;

    @Schema(description = "Data de registro", example = "2024-01-15T10:30:00")
    private LocalDateTime dataRegistro;

    @Schema(description = "Status da ocorrência", example = "Pendente", allowableValues = {"Pendente", "Em Andamento", "Concluído", "Cancelado"})
    private String status;

    @Schema(description = "Descrição da solução (apenas quando concluída)", example = "Trocada a torneira e vedado o vazamento")
    private String solucaoDescricao;

    @Schema(description = "Data de conclusão", example = "2024-01-16T14:00:00")
    private LocalDateTime conclusaoData;

    @Schema(description = "ID do morador", example = "1")
    private Integer idMorador;

    @Schema(description = "Nome do morador", example = "João Silva")
    private String nomeMorador;

    @Schema(description = "ID da categoria", example = "1")
    private Integer idCategoria;

    @Schema(description = "Nome da categoria", example = "Hidráulica")
    private String nomeCategoria;
}