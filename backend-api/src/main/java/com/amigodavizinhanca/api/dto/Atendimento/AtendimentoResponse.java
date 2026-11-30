package com.amigodavizinhanca.api.dto.Atendimento;

import com.amigodavizinhanca.api.database.model.EquipeManutencaoEntity;
import com.amigodavizinhanca.api.database.model.OcorrenciaEntity;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class AtendimentoResponse {
    private Integer idAtendimentoManutencao;
    private LocalDateTime dataAtendimento;
    private String responsavel;
    private String tipoAtividade;
    private String descricaoAtividade;
    private String resultado;
    private Integer idOcorrencia;
    private String tituloOcorrencia;
    private Integer idEquipe;
    private String nomeEquipe;
}