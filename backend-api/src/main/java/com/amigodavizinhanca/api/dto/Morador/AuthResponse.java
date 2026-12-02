package com.amigodavizinhanca.api.dto.Morador;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Token de acesso e dados do morador autenticado")
public record AuthResponse(
        @Schema(example = "Bearer") String tokenType,
        @Schema(description = "Token JWT para enviar no cabeçalho Authorization") String accessToken,
        @Schema(description = "Validade do token em segundos", example = "3600") long expiresIn,
        MoradorResponse morador) {
}
