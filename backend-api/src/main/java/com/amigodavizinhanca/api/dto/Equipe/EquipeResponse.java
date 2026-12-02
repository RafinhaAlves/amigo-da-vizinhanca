package com.amigodavizinhanca.api.dto.Equipe;

import com.amigodavizinhanca.api.database.model.StatusEquipe;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
@Schema(description = "Dados da equipe retornados pela API")
public class EquipeResponse {
    @Schema(description = "ID único da equipe", example = "1")
    private int idEquipeManutencao;

    @Schema(description = "Nome da equipe", example = "Equipe Hidráulica")
    private String nomeEquipe;

    @Schema(description = "Tipo de serviço", example = "Hidráulica")
    private String tipoServico;

    @Schema(description = "Telefone de contato", example = "1133334444")
    private String telefoneContato;

    @Schema(description = "Status da equipe", example = "ATIVA", allowableValues = {"ATIVA", "INATIVA"})
    private StatusEquipe statusEquipe;
}