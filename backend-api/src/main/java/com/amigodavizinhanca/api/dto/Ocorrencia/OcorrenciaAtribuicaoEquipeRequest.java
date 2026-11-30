package com.amigodavizinhanca.api.dto.Ocorrencia;

import jakarta.validation.constraints.Min;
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
public class OcorrenciaAtribuicaoEquipeRequest {
    @NotNull
    private Integer idEquipe;

    private LocalDateTime prazoEstimado;

    @Size(max = 20)
    private String prioridade;
}