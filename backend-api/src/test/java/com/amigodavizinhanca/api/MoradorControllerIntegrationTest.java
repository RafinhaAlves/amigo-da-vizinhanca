package com.amigodavizinhanca.api;

import com.amigodavizinhanca.api.dto.Morador.MoradorLoginRequest;
import com.amigodavizinhanca.api.dto.Morador.MoradorRequest;
import com.amigodavizinhanca.api.dto.Morador.MoradorResponse;
import com.amigodavizinhanca.api.dto.Morador.AuthResponse;
import com.amigodavizinhanca.api.database.repository.iMoradorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class MoradorControllerIntegrationTest {

    @LocalServerPort
    private int port;

    private WebTestClient webTestClient;
    @Autowired
    private JwtEncoder jwtEncoder;
    @Autowired
    private iMoradorRepository moradorRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    private final AtomicInteger createdMoradorId = new AtomicInteger();
    private final AtomicInteger testCounter = new AtomicInteger();

    @BeforeEach
    void setUp() {
        this.webTestClient = AuthenticatedTestClient.create(port, jwtEncoder);
    }

    private String uniqueEmail(String base) {
        int counter = testCounter.incrementAndGet();
        return base.replace("@", counter + "@");
    }

    @Test
    void register_shouldCreateMoradorAndReturn201() {
        String email = uniqueEmail("joao@email.com");
        MoradorRequest request = createValidRequest("João Silva", email);

        unauthenticatedClient().post()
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
        String storedPassword = moradorRepository.findByEmail(email).orElseThrow().getSenha();
        assertThat(storedPassword).isNotEqualTo(request.getSenha());
        assertThat(passwordEncoder.matches(request.getSenha(), storedPassword)).isTrue();
    }

    @Test
    void register_withDuplicateEmail_shouldReturn409() {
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
                .expectStatus().isEqualTo(409)
                .expectBody()
                .jsonPath("$.status").isEqualTo(409)
                .jsonPath("$.error").isEqualTo("Conflict")
                .jsonPath("$.message").isEqualTo("Email já cadastrado");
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
    void login_shouldReturnTokenAndMorador_whenCredentialsValid() {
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

        AuthResponse response = unauthenticatedClient().post()
                .uri("/v1/moradores/login")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(loginRequest)
                .exchange()
                .expectStatus().isOk()
                .expectBody(AuthResponse.class)
                .returnResult()
                .getResponseBody();

        assertThat(response).isNotNull();
        assertThat(response.accessToken()).isNotBlank();
        assertThat(response.tokenType()).isEqualTo("Bearer");
        assertThat(response.expiresIn()).isPositive();
        assertThat(response.morador().getNome()).isEqualTo("Maria Santos");
        assertThat(response.morador().getEmail()).isEqualTo(email);

        WebTestClient tokenClient = WebTestClient.bindToServer()
                .baseUrl("http://localhost:" + port)
                .defaultHeader("Authorization", "Bearer " + response.accessToken())
                .build();
        tokenClient.get()
                .uri("/v1/moradores/{id}", response.morador().getIdMorador())
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    void login_shouldReturn401_whenCredentialsInvalid() {
        MoradorLoginRequest loginRequest = new MoradorLoginRequest();
        loginRequest.setEmail("inexistente@email.com");
        loginRequest.setSenha("Senha@1234");

        webTestClient.post()
                .uri("/v1/moradores/login")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(loginRequest)
                .exchange()
                .expectStatus().isUnauthorized()
                .expectBody()
                .jsonPath("$.status").isEqualTo(401)
                .jsonPath("$.error").isEqualTo("Unauthorized")
                .jsonPath("$.message").isEqualTo("Credenciais inválidas");
    }

    @Test
    void findById_withoutToken_shouldReturn401() {
        WebTestClient unauthenticatedClient = unauthenticatedClient();
        unauthenticatedClient.get()
                .uri("/v1/moradores/{id}", 1)
                .exchange()
                .expectStatus().isUnauthorized()
                .expectBody()
                .jsonPath("$.status").isEqualTo(401)
                .jsonPath("$.error").isEqualTo("Unauthorized")
                .jsonPath("$.path").isEqualTo("/v1/moradores/1");

        unauthenticatedClient.get()
                .uri("/v1/categorias")
                .exchange()
                .expectStatus().isOk();

        unauthenticatedClient.post()
                .uri("/v1/categorias")
                .exchange()
                .expectStatus().isUnauthorized();

        unauthenticatedClient.mutate()
                .defaultHeader("Authorization", "Bearer invalid-token")
                .build()
                .get()
                .uri("/v1/moradores/1")
                .exchange()
                .expectStatus().isUnauthorized();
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
    void update_withDuplicateEmail_shouldReturn409() {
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
                .expectStatus().isEqualTo(409)
                .expectBody()
                .jsonPath("$.status").isEqualTo(409)
                .jsonPath("$.error").isEqualTo("Conflict")
                .jsonPath("$.message").isEqualTo("Email já cadastrado");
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

    private WebTestClient unauthenticatedClient() {
        return WebTestClient.bindToServer()
                .baseUrl("http://localhost:" + port)
                .build();
    }
}