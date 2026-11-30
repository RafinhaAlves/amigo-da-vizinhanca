package com.amigodavizinhanca.api.dto.Equipe;

import com.amigodavizinhanca.api.database.model.StatusEquipe;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class EquipeResponse {
    private int idEquipeManutencao;
    private String nomeEquipe;
    private String tipoServico;
    private String telefoneContato;
    private StatusEquipe statusEquipe;
}