package com.amigodavizinhanca.api.dto.Ocorrencia;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
@Schema(description = "Dados para criação de ocorrência")
public class OcorrenciaRequest {
    @Schema(description = "Título da ocorrência", example = "Vazamento na cozinha", maxLength = 100, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    @Size(max = 100)
    private String titulo;

    @Schema(description = "Descrição detalhada do problema", example = "Vazamento na pia da cozinha desde ontem", maxLength = 5000, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    @Size(max = 5000)
    private String descricao;

    @Schema(description = "ID da categoria", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private Integer idCategoria;

    @Schema(description = "ID do morador (preenchido automaticamente pelo usuário autenticado)", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private Integer idMorador;

    @Schema(description = "Endereço onde ocorre o problema", example = "Rua das Flores, 123 - Centro", maxLength = 200, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    @Size(max = 200)
    private String enderecoProblema;
}