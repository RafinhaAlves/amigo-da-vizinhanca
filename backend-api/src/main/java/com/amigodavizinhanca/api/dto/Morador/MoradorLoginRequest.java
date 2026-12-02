package com.amigodavizinhanca.api.dto.Morador;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Credenciais para login de morador")
public class MoradorLoginRequest {
    @Schema(description = "Email do morador", example = "joao@email.com", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    @Email
    private String email;

    @Schema(description = "Senha", example = "Senha@123", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String senha;
}