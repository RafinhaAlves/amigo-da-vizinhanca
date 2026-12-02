package com.amigodavizinhanca.api.exception;

import com.amigodavizinhanca.api.AuthenticatedTestClient;
import com.amigodavizinhanca.api.dto.Ocorrencia.OcorrenciaRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class GlobalExceptionHandlerTest {

    @LocalServerPort
    private int port;

    private WebTestClient webTestClient;

    @Autowired
    private JwtEncoder jwtEncoder;

    @BeforeEach
    void setUp() {
        this.webTestClient = AuthenticatedTestClient.create(port, jwtEncoder);
    }

    @Test
    void validationErrorResponse_shouldReturnStandardizedFormat() {
        OcorrenciaRequest invalidRequest = new OcorrenciaRequest();
        invalidRequest.setTitulo("");
        invalidRequest.setDescricao("");
        invalidRequest.setIdCategoria(null);
        invalidRequest.setIdMorador(null);
        invalidRequest.setEnderecoProblema("");

        webTestClient.post()
                .uri("/v1/ocorrencias")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(invalidRequest)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.timestamp").exists()
                .jsonPath("$.status").isEqualTo(400)
                .jsonPath("$.error").isEqualTo("Validation Error")
                .jsonPath("$.message").isEqualTo("Invalid request payload")
                .jsonPath("$.path").isEqualTo("/v1/ocorrencias")
                .jsonPath("$.validationErrors").exists()
                .jsonPath("$.validationErrors.titulo").exists()
                .jsonPath("$.validationErrors.descricao").exists()
                .jsonPath("$.validationErrors.idCategoria").exists()
                .jsonPath("$.validationErrors.idMorador").exists()
                .jsonPath("$.validationErrors.enderecoProblema").exists();
    }

    @Test
    void entityNotFoundErrorResponse_shouldReturnStandardizedFormat() {
        // Morador is checked first in the service, so it will throw "Morador não encontrado" first
        OcorrenciaRequest requestWithInvalidMorador = new OcorrenciaRequest();
        requestWithInvalidMorador.setTitulo("Teste");
        requestWithInvalidMorador.setDescricao("Descrição teste");
        requestWithInvalidMorador.setIdCategoria(1); // Valid categoria
        requestWithInvalidMorador.setIdMorador(999999); // Invalid morador
        requestWithInvalidMorador.setEnderecoProblema("Rua Teste");

        webTestClient.post()
                .uri("/v1/ocorrencias")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestWithInvalidMorador)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.timestamp").exists()
                .jsonPath("$.status").isEqualTo(404)
                .jsonPath("$.error").isEqualTo("Not Found")
                .jsonPath("$.message").isEqualTo("Morador não encontrado com id: 999999")
                .jsonPath("$.path").isEqualTo("/v1/ocorrencias")
                .jsonPath("$.validationErrors").isEmpty();
    }

    @Test
    void malformedJson_shouldReturnStandardizedBadRequest() {
        webTestClient.post()
                .uri("/v1/moradores")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.status").isEqualTo(400)
                .jsonPath("$.error").isEqualTo("Bad Request")
                .jsonPath("$.message").isEqualTo("O corpo da requisição está ausente ou em formato inválido.")
                .jsonPath("$.path").isEqualTo("/v1/moradores");
    }
}