package com.amigodavizinhanca.api;

import com.amigodavizinhanca.api.dto.Morador.MoradorLoginRequest;
import com.amigodavizinhanca.api.dto.Morador.MoradorRequest;
import com.amigodavizinhanca.api.dto.Morador.MoradorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class MoradorControllerIntegrationTest {

    @LocalServerPort
    private int port;

    private WebTestClient webTestClient;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final AtomicInteger createdMoradorId = new AtomicInteger();
    private final AtomicInteger testCounter = new AtomicInteger();

    @BeforeEach
    void setUp() {
        this.webTestClient = WebTestClient.bindToServer()
                .baseUrl("http://localhost:" + port)
                .build();
    }

    private String uniqueEmail(String base) {
        int counter = testCounter.incrementAndGet();
        return base.replace("@", counter + "@");
    }

    @Test
    void register_shouldCreateMoradorAndReturn201() {
        String email = uniqueEmail("joao@email.com");
        MoradorRequest request = createValidRequest("João Silva", email);

        webTestClient.post()
                .uri("/v1/moradores")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(MoradorResponse.class)
                .value(response -> {
                    assertThat(response.getIdMorador()).isGreaterThan(0);
                    assertThat(response.getNome()).isEqualTo("João Silva");
                    assertThat(response.getEmail()).isEqualTo(email);
                    assertThat(response.getTelefone()).isEqualTo("81999999999");
                    createdMoradorId.set(response.getIdMorador());
                });
    }

    @Test
    void register_withDuplicateEmail_shouldReturn400() {
        String email = uniqueEmail("joao@email.com");
        MoradorRequest request = createValidRequest("João Silva", email);

        webTestClient.post()
                .uri("/v1/moradores")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated();

        webTestClient.post()
                .uri("/v1/moradores")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.status").isEqualTo(400)
                .jsonPath("$.error").isEqualTo("Bad Request")
                .jsonPath("$.message").isEqualTo("Email já cadastrado: " + email);
    }

    @Test
    void register_withInvalidData_shouldReturn400() {
        MoradorRequest invalidRequest = new MoradorRequest();
        invalidRequest.setNome("");
        invalidRequest.setEmail("invalid-email");
        invalidRequest.setTelefone("abc");
        invalidRequest.setCep("invalid");
        invalidRequest.setMunicipio("");
        invalidRequest.setLogradouro("");
        invalidRequest.setRua("");
        invalidRequest.setNumero("");
        invalidRequest.setSenha("123");

        webTestClient.post()
                .uri("/v1/moradores")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(invalidRequest)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.status").isEqualTo(400)
                .jsonPath("$.error").isEqualTo("Validation Error")
                .jsonPath("$.validationErrors.nome").exists()
                .jsonPath("$.validationErrors.email").exists()
                .jsonPath("$.validationErrors.telefone").exists()
                .jsonPath("$.validationErrors.cep").exists()
                .jsonPath("$.validationErrors.municipio").exists()
                .jsonPath("$.validationErrors.logradouro").exists()
                .jsonPath("$.validationErrors.rua").exists()
                .jsonPath("$.validationErrors.numero").exists()
                .jsonPath("$.validationErrors.senha").exists();
    }

    @Test
    void login_shouldReturnMorador_whenCredentialsValid() {
        String email = uniqueEmail("maria@email.com");
        MoradorRequest request = createValidRequest("Maria Santos", email);
        webTestClient.post()
                .uri("/v1/moradores")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated();

        MoradorLoginRequest loginRequest = new MoradorLoginRequest();
        loginRequest.setEmail(email);
        loginRequest.setSenha("Senha@1234");

        webTestClient.post()
                .uri("/v1/moradores/login")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(loginRequest)
                .exchange()
                .expectStatus().isOk()
                .expectBody(MoradorResponse.class)
                .value(response -> {
                    assertThat(response.getNome()).isEqualTo("Maria Santos");
                    assertThat(response.getEmail()).isEqualTo(email);
                });
    }

    @Test
    void login_shouldReturn400_whenCredentialsInvalid() {
        MoradorLoginRequest loginRequest = new MoradorLoginRequest();
        loginRequest.setEmail("inexistente@email.com");
        loginRequest.setSenha("Senha@1234");

        webTestClient.post()
                .uri("/v1/moradores/login")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(loginRequest)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.status").isEqualTo(400)
                .jsonPath("$.error").isEqualTo("Bad Request")
                .jsonPath("$.message").isEqualTo("Credenciais inválidas");
    }

    @Test
    void findById_shouldReturnMorador_whenExists() {
        String email = uniqueEmail("pedro@email.com");
        MoradorRequest request = createValidRequest("Pedro Oliveira", email);
        webTestClient.post()
                .uri("/v1/moradores")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(MoradorResponse.class)
                .value(response -> createdMoradorId.set(response.getIdMorador()));

        webTestClient.get()
                .uri("/v1/moradores/{id}", createdMoradorId.get())
                .exchange()
                .expectStatus().isOk()
                .expectBody(MoradorResponse.class)
                .value(response -> {
                    assertThat(response.getIdMorador()).isEqualTo(createdMoradorId.get());
                    assertThat(response.getNome()).isEqualTo("Pedro Oliveira");
                    assertThat(response.getEmail()).isEqualTo(email);
                });
    }

    @Test
    void findById_shouldReturn404_whenNotExists() {
        webTestClient.get()
                .uri("/v1/moradores/{id}", 999999)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.status").isEqualTo(404)
                .jsonPath("$.error").isEqualTo("Not Found")
                .jsonPath("$.message").isEqualTo("Morador não encontrado com id: 999999");
    }

    @Test
    void findAll_shouldReturnListOfMoradores() {
        String email1 = uniqueEmail("ana@email.com");
        String email2 = uniqueEmail("carlos@email.com");

        webTestClient.post()
                .uri("/v1/moradores")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(createValidRequest("Ana Costa", email1))
                .exchange()
                .expectStatus().isCreated();

        webTestClient.post()
                .uri("/v1/moradores")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(createValidRequest("Carlos Lima", email2))
                .exchange()
                .expectStatus().isCreated();

        webTestClient.get()
                .uri("/v1/moradores")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(MoradorResponse.class)
                .hasSize(2)
                .value(list -> {
                    assertThat(list).extracting(MoradorResponse::getEmail)
                            .containsExactlyInAnyOrder(email1, email2);
                });
    }

    @Test
    void update_shouldUpdateMoradorAndReturn200() {
        String email = uniqueEmail("lucas@email.com");
        MoradorRequest request = createValidRequest("Lucas Pereira", email);
        webTestClient.post()
                .uri("/v1/moradores")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(MoradorResponse.class)
                .value(response -> createdMoradorId.set(response.getIdMorador()));

        String newEmail = uniqueEmail("lucas.novo@email.com");
        MoradorRequest updateRequest = createValidRequest("Lucas Pereira Atualizado", newEmail);

        webTestClient.put()
                .uri("/v1/moradores/{id}", createdMoradorId.get())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(updateRequest)
                .exchange()
                .expectStatus().isOk()
                .expectBody(MoradorResponse.class)
                .value(response -> {
                    assertThat(response.getIdMorador()).isEqualTo(createdMoradorId.get());
                    assertThat(response.getNome()).isEqualTo("Lucas Pereira Atualizado");
                    assertThat(response.getEmail()).isEqualTo(newEmail);
                });
    }

    @Test
    void update_withDuplicateEmail_shouldReturn400() {
        String email1 = uniqueEmail("user1@email.com");
        webTestClient.post()
                .uri("/v1/moradores")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(createValidRequest("User 1", email1))
                .exchange()
                .expectStatus().isCreated();

        String email2 = uniqueEmail("user2@email.com");
        AtomicInteger id2 = new AtomicInteger();
        webTestClient.post()
                .uri("/v1/moradores")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(createValidRequest("User 2", email2))
                .exchange()
                .expectStatus().isCreated()
                .expectBody(MoradorResponse.class)
                .value(response -> id2.set(response.getIdMorador()));

        MoradorRequest updateRequest = createValidRequest("User 2 Updated", email1);

        webTestClient.put()
                .uri("/v1/moradores/{id}", id2.get())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(updateRequest)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.status").isEqualTo(400)
                .jsonPath("$.error").isEqualTo("Bad Request")
                .jsonPath("$.message").isEqualTo("Email já cadastrado: " + email1);
    }

    @Test
    void update_shouldReturn404_whenNotExists() {
        webTestClient.put()
                .uri("/v1/moradores/{id}", 999999)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(createValidRequest("Inexistente", uniqueEmail("inexistente@email.com")))
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.status").isEqualTo(404)
                .jsonPath("$.error").isEqualTo("Not Found")
                .jsonPath("$.message").isEqualTo("Morador não encontrado com id: 999999");
    }

    @Test
    void delete_shouldDeleteMoradorAndReturn204() {
        String email = uniqueEmail("fernando@email.com");
        MoradorRequest request = createValidRequest("Fernando Alves", email);
        webTestClient.post()
                .uri("/v1/moradores")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(MoradorResponse.class)
                .value(response -> createdMoradorId.set(response.getIdMorador()));

        webTestClient.delete()
                .uri("/v1/moradores/{id}", createdMoradorId.get())
                .exchange()
                .expectStatus().isNoContent();

        webTestClient.get()
                .uri("/v1/moradores/{id}", createdMoradorId.get())
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void delete_shouldReturn404_whenNotExists() {
        webTestClient.delete()
                .uri("/v1/moradores/{id}", 999999)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.status").isEqualTo(404)
                .jsonPath("$.error").isEqualTo("Not Found")
                .jsonPath("$.message").isEqualTo("Morador não encontrado com id: 999999");
    }

    private MoradorRequest createValidRequest(String nome, String email) {
        MoradorRequest request = new MoradorRequest();
        request.setNome(nome);
        request.setEmail(email);
        request.setTelefone("81999999999");
        request.setCep("50000-000");
        request.setMunicipio("Recife");
        request.setLogradouro("Rua");
        request.setRua("Rua Teste");
        request.setNumero("123");
        request.setComplemento("Apto 1");
        request.setSenha("Senha@1234");
        return request;
    }
}