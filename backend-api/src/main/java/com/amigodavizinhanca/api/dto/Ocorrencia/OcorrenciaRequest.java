package com.amigodavizinhanca.api.dto.Ocorrencia;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter 
@Setter
@NoArgsConstructor 
@AllArgsConstructor
@ToString
@Builder 
public class OcorrenciaRequest {
    @NotBlank 
    private String titulo;
    @NotBlank 
    private String descricao;
    @NotNull  
    private int idCategoria;
    @NotBlank
    private String enderecoProblema;
}
