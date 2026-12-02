package com.amigodavizinhanca.api.dto.Categoria;

import org.jspecify.annotations.NullMarked;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
@NullMarked
@Schema(description = "Dados da categoria retornados pela API")
public class CategoriaResponse {
    @Schema(description = "ID único da categoria", example = "1")
    private int idCategoria;

    @Schema(description = "Nome da categoria", example = "Iluminação Pública")
    private String nome;

    @Schema(description = "Descrição da categoria", example = "Problemas com iluminação pública")
    private String descricao;
}