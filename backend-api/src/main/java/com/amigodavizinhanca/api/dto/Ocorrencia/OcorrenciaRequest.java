package com.amigodavizinhanca.api.dto.Ocorrencia;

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
public class OcorrenciaRequest {
    @NotBlank
    @Size(max = 100)
    private String titulo;

    @NotBlank
    @Size(max = 5000)
    private String descricao;

    @NotNull
    private Integer idCategoria;

    @NotNull
    private Integer idMorador;

    @NotBlank
    @Size(max = 200)
    private String enderecoProblema;
}