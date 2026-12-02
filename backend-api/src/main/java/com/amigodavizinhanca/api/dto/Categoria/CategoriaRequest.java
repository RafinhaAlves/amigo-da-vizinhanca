package com.amigodavizinhanca.api.dto.Categoria;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
@Schema(description = "Dados para cadastro de categoria")
public class CategoriaRequest {
    @Schema(description = "Nome da categoria", example = "Iluminação Pública", maxLength = 50, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    @Size(max = 50)
    private String nome;

    @Schema(description = "Descrição da categoria", example = "Problemas com iluminação pública", maxLength = 200, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    @Size(max = 200)
    private String descricao;
}