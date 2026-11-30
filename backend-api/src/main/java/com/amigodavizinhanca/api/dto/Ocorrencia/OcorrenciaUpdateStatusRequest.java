package com.amigodavizinhanca.api.dto.Ocorrencia;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class OcorrenciaUpdateStatusRequest {
    @NotBlank
    private String status;
}