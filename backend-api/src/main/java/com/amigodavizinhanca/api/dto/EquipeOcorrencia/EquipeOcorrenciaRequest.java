package com.amigodavizinhanca.api.dto.EquipeOcorrencia;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
@Schema(description = "Dados para atribuição de equipe a ocorrência (DTO completo)")
public class EquipeOcorrenciaRequest {
    @Schema(description = "ID da ocorrência", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "ID da ocorrência é obrigatório")
    private Integer idOcorrencia;

    @Schema(description = "ID da equipe", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "ID da equipe é obrigatório")
    private Integer idEquipe;

    @Schema(description = "Data de atribuição", example = "2024-01-15T10:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Data de atribuição é obrigatória")
    private LocalDateTime dataAtribuicao;

    @Schema(description = "Prazo estimado", example = "2024-01-20", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Prazo estimado é obrigatório")
    private LocalDate prazoEstimado;

    @Schema(description = "Prioridade de atribuição", example = "ALTA", allowableValues = {"BAIXA", "MEDIA", "ALTA"}, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Prioridade de atribuição é obrigatória")
    private String prioridadeAtribuicao;
}