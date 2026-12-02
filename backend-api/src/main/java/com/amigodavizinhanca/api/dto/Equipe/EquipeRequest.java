package com.amigodavizinhanca.api.dto.Equipe;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
@Schema(description = "Dados para cadastro de equipe de manutenção")
public class EquipeRequest {
    @Schema(description = "Nome da equipe", example = "Equipe Hidráulica", maxLength = 100, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    @Size(max = 100)
    private String nomeEquipe;

    @Schema(description = "Tipo de serviço", example = "Hidráulica", maxLength = 100, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    @Size(max = 100)
    private String tipoServico;

    @Schema(description = "Telefone de contato (apenas dígitos)", example = "1133334444", maxLength = 15, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    @Size(max = 15)
    @Pattern(regexp = "\\d+", message = "Telefone deve conter apenas dígitos")
    private String telefoneContato;
}