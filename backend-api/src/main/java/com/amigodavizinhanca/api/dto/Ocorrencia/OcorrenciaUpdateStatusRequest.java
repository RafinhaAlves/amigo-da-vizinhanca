package com.amigodavizinhanca.api.dto.Ocorrencia;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
@Schema(description = "Dados para atualização de status de ocorrência")
public class OcorrenciaUpdateStatusRequest {
    @Schema(description = "Novo status", example = "EM_ANDAMENTO", allowableValues = {"PENDENTE", "EM_ANDAMENTO", "CONCLUIDO", "CANCELADO"}, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String status;
}