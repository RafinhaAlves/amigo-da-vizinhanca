package com.amigodavizinhanca.api.dto.Equipe;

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
public class EquipeRequest {
    @NotBlank
    @Size(max = 100)
    private String nomeEquipe;

    @NotBlank
    @Size(max = 100)
    private String tipoServico;

    @NotBlank
    @Size(max = 15)
    @Pattern(regexp = "\\d+", message = "Telefone deve conter apenas dígitos")
    private String telefoneContato;
}