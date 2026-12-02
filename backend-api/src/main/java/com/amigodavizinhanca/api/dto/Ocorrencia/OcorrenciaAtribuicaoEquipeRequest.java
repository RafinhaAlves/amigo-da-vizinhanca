package com.amigodavizinhanca.api.dto.Ocorrencia;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
@Schema(description = "Dados para atribuição de equipe a ocorrência")
public class OcorrenciaAtribuicaoEquipeRequest {
    @Schema(description = "ID da equipe", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private Integer idEquipe;

    @Schema(description = "Prazo estimado para conclusão", example = "2024-01-20T10:00:00")
    private LocalDateTime prazoEstimado;

    @Schema(description = "Prioridade da atribuição", example = "ALTA", allowableValues = {"BAIXA", "MEDIA", "ALTA"}, maxLength = 20)
    @Size(max = 20)
    private String prioridade;
}