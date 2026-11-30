package com.amigodavizinhanca.api.dto.EquipeOcorrencia;

import jakarta.validation.constraints.FutureOrPresent;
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
public class EquipeOcorrenciaRequest {
    @NotNull(message = "ID da ocorrência é obrigatório")
    private Integer idOcorrencia;

    @NotNull(message = "ID da equipe é obrigatório")
    private Integer idEquipe;

    @NotNull(message = "Data de atribuição é obrigatória")
    private LocalDateTime dataAtribuicao;

    @NotNull(message = "Prazo estimado é obrigatório")
    @FutureOrPresent(message = "Prazo estimado deve ser hoje ou no futuro")
    private LocalDate prazoEstimado;

    @NotNull(message = "Prioridade de atribuição é obrigatória")
    private String prioridadeAtribuicao;
}