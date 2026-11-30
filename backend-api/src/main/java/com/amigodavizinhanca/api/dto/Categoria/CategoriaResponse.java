package com.amigodavizinhanca.api.dto.Categoria;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class CategoriaResponse {
    private int idCategoria;
    private String nome;
    private String descricao;
}