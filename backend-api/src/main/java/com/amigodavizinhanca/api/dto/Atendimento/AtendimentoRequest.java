package com.amigodavizinhanca.api.dto.Atendimento;

import jakarta.validation.constraints.NotBlank;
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
public class AtendimentoRequest {
    @NotNull(message = "ID da ocorrência é obrigatório")
    private Integer idOcorrencia;

    @NotNull(message = "ID da equipe é obrigatório")
    private Integer idEquipe;

    @NotNull(message = "Data de atendimento é obrigatória")
    private LocalDateTime dataAtendimento;

    @NotBlank(message = "Responsável é obrigatório")
    @Size(max = 100, message = "Responsável deve ter no máximo 100 caracteres")
    private String responsavel;

    @NotBlank(message = "Tipo de atividade é obrigatório")
    @Size(max = 50, message = "Tipo de atividade deve ter no máximo 50 caracteres")
    private String tipoAtividade;

    @NotBlank(message = "Descrição da atividade é obrigatória")
    @Size(max = 200, message = "Descrição da atividade deve ter no máximo 200 caracteres")
    private String descricaoAtividade;

    @NotBlank(message = "Resultado é obrigatório")
    @Size(max = 200, message = "Resultado deve ter no máximo 200 caracteres")
    private String resultado;
}