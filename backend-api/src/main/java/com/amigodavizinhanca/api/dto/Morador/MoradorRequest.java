package com.amigodavizinhanca.api.dto.Morador;

import jakarta.validation.constraints.Email;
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
public class MoradorRequest {
    @NotBlank
    @Size(max = 100)
    private String nome;

    @NotBlank
    @Email
    @Size(max = 100)
    private String email;

    @NotBlank
    @Size(max = 15)
    @Pattern(regexp = "\\d+", message = "Telefone deve conter apenas dígitos")
    private String telefone;

    @NotBlank
    @Size(min = 8, max = 9)
    @Pattern(regexp = "\\d{5}-?\\d{3}", message = "CEP deve estar no formato 00000-000 ou 00000000")
    private String cep;

    @NotBlank
    @Size(max = 100)
    private String municipio;

    @NotBlank
    @Size(max = 30)
    private String logradouro;

    @NotBlank
    @Size(max = 150)
    private String rua;

    @NotBlank
    @Size(max = 3)
    private String numero;

    @Size(max = 100)
    private String complemento;

    @NotBlank
    @Size(min = 8)
    private String senha;
}