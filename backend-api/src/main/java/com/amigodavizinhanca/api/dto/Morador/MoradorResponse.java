package com.amigodavizinhanca.api.dto.Morador;

import org.jspecify.annotations.NullMarked;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
@Schema(description = "Dados do morador retornado pela API")
@NullMarked
public class MoradorResponse {
    @Schema(description = "ID único do morador", example = "1")
    private int idMorador;

    @Schema(description = "Nome completo", example = "João Silva")
    private String nome;

    @Schema(description = "Email", example = "joao@email.com")
    private String email;

    @Schema(description = "Telefone com DDD", example = "11999999999")
    private String telefone;

    @Schema(description = "CEP", example = "01234-567")
    private String cep;

    @Schema(description = "Município", example = "São Paulo")
    private String municipio;

    @Schema(description = "Logradouro", example = "Rua")
    private String logradouro;

    @Schema(description = "Nome da rua", example = "Rua das Flores")
    private String rua;

    @Schema(description = "Número", example = "123")
    private String numero;

    @Schema(description = "Complemento", example = "Apto 45")
    private String complemento;
}