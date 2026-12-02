package com.amigodavizinhanca.api.dto.Atendimento;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.time.LocalDateTime;
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
@Schema(description = "Dados do atendimento retornados pela API")
public class AtendimentoResponse {
    @Schema(description = "ID único do atendimento", example = "1")
    private Integer idAtendimentoManutencao;

    @Schema(description = "Data do atendimento", example = "2024-01-15T10:00:00")
    private LocalDateTime dataAtendimento;

    @Schema(description = "Nome do responsável", example = "João Técnico")
    private String responsavel;

    @Schema(description = "Tipo de atividade", example = "Reparo")
    private String tipoAtividade;

    @Schema(description = "Descrição da atividade", example = "Trocada torneira")
    private String descricaoAtividade;

    @Schema(description = "Resultado do atendimento", example = "Vazamento resolvido")
    private String resultado;

    @Schema(description = "ID da ocorrência", example = "1")
    private Integer idOcorrencia;

    @Schema(description = "Título da ocorrência", example = "Vazamento na cozinha")
    private String tituloOcorrencia;

    @Schema(description = "ID da equipe", example = "1")
    private Integer idEquipe;

    @Schema(description = "Nome da equipe", example = "Equipe Hidráulica")
    private String nomeEquipe;
}