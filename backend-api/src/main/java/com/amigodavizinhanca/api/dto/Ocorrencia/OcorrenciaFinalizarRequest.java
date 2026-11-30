package com.amigodavizinhanca.api.dto.Ocorrencia;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class OcorrenciaFinalizarRequest {
    @NotBlank(message = "Descrição da solução é obrigatória para finalizar a ocorrência")
    @Size(max = 5000)
    private String solucaoDescricao;
}