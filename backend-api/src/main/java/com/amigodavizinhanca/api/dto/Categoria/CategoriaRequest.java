package com.amigodavizinhanca.api.dto.Categoria;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class CategoriaRequest {
    @NotBlank
    @Size(max = 50)
    private String nome;

    @NotBlank
    @Size(max = 200)
    private String descricao;
}