package com.amigodavizinhanca.api.dto.EquipeOcorrencia;

import com.amigodavizinhanca.api.database.model.PrioridadeAtribuicao;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
@Schema(description = "Dados de atribuição de equipe a ocorrência retornados pela API")
public class EquipeOcorrenciaResponse {
    @Schema(description = "ID da ocorrência", example = "1")
    private Integer idOcorrencia;

    @Schema(description = "ID da equipe", example = "1")
    private Integer idEquipe;

    @Schema(description = "Data de atribuição", example = "2024-01-15T10:00:00")
    private LocalDateTime dataAtribuicao;

    @Schema(description = "Prazo estimado", example = "2024-01-20")
    private LocalDate prazoEstimado;

    @Schema(description = "Prioridade de atribuição", example = "ALTA", allowableValues = {"BAIXA", "MEDIA", "ALTA"})
    private PrioridadeAtribuicao prioridadeAtribuicao;
}