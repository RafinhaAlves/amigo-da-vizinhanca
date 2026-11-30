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
    @NotBlank
    @Size(max = 5000)
    private String solucaoDescricao;
}