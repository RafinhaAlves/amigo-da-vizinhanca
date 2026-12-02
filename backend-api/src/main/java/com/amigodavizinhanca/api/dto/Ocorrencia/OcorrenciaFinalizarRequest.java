package com.amigodavizinhanca.api.dto.Ocorrencia;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
@Schema(description = "Dados para finalização de ocorrência")
public class OcorrenciaFinalizarRequest {
    @Schema(description = "Descrição da solução aplicada", example = "Trocada a torneira e vedado o vazamento", maxLength = 5000, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Descrição da solução é obrigatória para finalizar a ocorrência")
    @Size(max = 5000)
    private String solucaoDescricao;
}