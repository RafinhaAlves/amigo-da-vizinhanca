package com.amigodavizinhanca.api.dto.Morador;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class MoradorLoginRequest {
    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String senha;
}