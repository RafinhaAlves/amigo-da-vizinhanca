package com.amigodavizinhanca.api.dto.Morador;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Dados para cadastro de morador")
public class MoradorRequest {
    @Schema(description = "Nome completo do morador", example = "João Silva", maxLength = 100, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    @Size(max = 100)
    private String nome;

    @Schema(description = "Email do morador (único)", example = "joao@email.com", maxLength = 100, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    @Email
    @Size(max = 100)
    private String email;

    @Schema(description = "Telefone com DDD, apenas dígitos", example = "11999999999", maxLength = 15, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    @Size(max = 15)
    @Pattern(regexp = "\\d+", message = "Telefone deve conter apenas dígitos")
    private String telefone;

    @Schema(description = "CEP no formato 00000-000 ou 00000000", example = "01234-567", maxLength = 9, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    @Size(min = 8, max = 9)
    @Pattern(regexp = "\\d{5}-?\\d{3}", message = "CEP deve estar no formato 00000-000 ou 00000000")
    private String cep;

    @Schema(description = "Município", example = "São Paulo", maxLength = 100, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    @Size(max = 100)
    private String municipio;

    @Schema(description = "Logradouro (tipo: Rua, Avenida, etc.)", example = "Rua", maxLength = 30, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    @Size(max = 30)
    private String logradouro;

    @Schema(description = "Nome da rua", example = "Rua das Flores", maxLength = 150, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    @Size(max = 150)
    private String rua;

    @Schema(description = "Número do imóvel", example = "123", maxLength = 3, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    @Size(max = 3)
    private String numero;

    @Schema(description = "Complemento (opcional)", example = "Apto 45", maxLength = 100)
    @Size(max = 100)
    private String complemento;

    @Schema(description = "Senha (mínimo 8 caracteres)", example = "Senha@123", minLength = 8, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    @Size(min = 8)
    private String senha;
}