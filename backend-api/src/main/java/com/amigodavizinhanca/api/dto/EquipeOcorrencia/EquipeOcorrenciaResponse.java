package com.amigodavizinhanca.api.dto.EquipeOcorrencia;

import com.amigodavizinhanca.api.database.model.PrioridadeAtribuicao;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class EquipeOcorrenciaResponse {
    private Integer idOcorrencia;
    private Integer idEquipe;
    private LocalDateTime dataAtribuicao;
    private LocalDate prazoEstimado;
    private PrioridadeAtribuicao prioridadeAtribuicao;
}