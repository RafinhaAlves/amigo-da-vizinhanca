package com.amigodavizinhanca.api.dto.Morador;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class MoradorResponse {
    private int idMorador;
    private String nome;
    private String email;
    private String telefone;
    private String cep;
    private String municipio;
    private String logradouro;
    private String rua;
    private String numero;
    private String complemento;
}