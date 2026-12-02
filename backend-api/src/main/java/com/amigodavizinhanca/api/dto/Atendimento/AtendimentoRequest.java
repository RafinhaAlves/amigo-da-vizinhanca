package com.amigodavizinhanca.api.dto.Atendimento;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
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
@Schema(description = "Dados para criação de atendimento de manutenção")
public class AtendimentoRequest {
    @Schema(description = "ID da ocorrência", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "ID da ocorrência é obrigatório")
    private Integer idOcorrencia;

    @Schema(description = "ID da equipe", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "ID da equipe é obrigatório")
    private Integer idEquipe;

    @Schema(description = "Data de atendimento", example = "2024-01-15T10:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Data de atendimento é obrigatória")
    private LocalDateTime dataAtendimento;

    @Schema(description = "Nome do responsável", example = "João Técnico", maxLength = 100, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Responsável é obrigatório")
    @Size(max = 100, message = "Responsável deve ter no máximo 100 caracteres")
    private String responsavel;

    @Schema(description = "Tipo de atividade", example = "Reparo", maxLength = 50, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Tipo de atividade é obrigatório")
    @Size(max = 50, message = "Tipo de atividade deve ter no máximo 50 caracteres")
    private String tipoAtividade;

    @Schema(description = "Descrição da atividade", example = "Trocada torneira", maxLength = 200, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Descrição da atividade é obrigatória")
    @Size(max = 200, message = "Descrição da atividade deve ter no máximo 200 caracteres")
    private String descricaoAtividade;

    @Schema(description = "Resultado do atendimento", example = "Vazamento resolvido", maxLength = 200, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Resultado é obrigatório")
    @Size(max = 200, message = "Resultado deve ter no máximo 200 caracteres")
    private String resultado;
}