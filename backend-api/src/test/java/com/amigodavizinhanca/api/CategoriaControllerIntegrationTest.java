package com.amigodavizinhanca.api;

import com.amigodavizinhanca.api.dto.Categoria.CategoriaRequest;
import com.amigodavizinhanca.api.dto.Categoria.CategoriaResponse;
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
class CategoriaControllerIntegrationTest {

    @LocalServerPort
    private int port;

    private WebTestClient webTestClient;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final AtomicInteger createdCategoriaId = new AtomicInteger();
    private final AtomicInteger testCounter = new AtomicInteger();

    @BeforeEach
    void setUp() {
        this.webTestClient = WebTestClient.bindToServer()
                .baseUrl("http://localhost:" + port)
                .build();
    }

    private String uniqueNome(String base) {
        int counter = testCounter.incrementAndGet();
        return base + "_" + counter;
    }

    @Test
    void create_shouldCreateCategoriaAndReturn201() {
        String nome = uniqueNome("Manutenção");
        CategoriaRequest request = createValidRequest(nome, "Serviços de manutenção geral");

        webTestClient.post()
                .uri("/v1/categorias")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(CategoriaResponse.class)
                .value(response -> {
                    assertThat(response.getIdCategoria()).isGreaterThan(0);
                    assertThat(response.getNome()).isEqualTo(nome);
                    assertThat(response.getDescricao()).isEqualTo("Serviços de manutenção geral");
                    createdCategoriaId.set(response.getIdCategoria());
                });
    }

    @Test
    void create_withDuplicateNome_shouldReturn400() {
        String nome = uniqueNome("Limpeza");
        CategoriaRequest request = createValidRequest(nome, "Serviços de limpeza");

        webTestClient.post()
                .uri("/v1/categorias")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated();

        webTestClient.post()
                .uri("/v1/categorias")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.status").isEqualTo(400)
                .jsonPath("$.error").isEqualTo("Bad Request")
                .jsonPath("$.message").isEqualTo("Categoria já cadastrada com o nome: " + nome);
    }

    @Test
    void create_withInvalidData_shouldReturn400() {
        CategoriaRequest invalidRequest = new CategoriaRequest();
        invalidRequest.setNome("");
        invalidRequest.setDescricao("");

        webTestClient.post()
                .uri("/v1/categorias")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(invalidRequest)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.status").isEqualTo(400)
                .jsonPath("$.error").isEqualTo("Validation Error")
                .jsonPath("$.validationErrors.nome").exists()
                .jsonPath("$.validationErrors.descricao").exists();
    }

    @Test
    void findById_shouldReturnCategoria_whenExists() {
        String nome = uniqueNome("Segurança");
        CategoriaRequest request = createValidRequest(nome, "Serviços de segurança");
        webTestClient.post()
                .uri("/v1/categorias")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(CategoriaResponse.class)
                .value(response -> createdCategoriaId.set(response.getIdCategoria()));

        webTestClient.get()
                .uri("/v1/categorias/{id}", createdCategoriaId.get())
                .exchange()
                .expectStatus().isOk()
                .expectBody(CategoriaResponse.class)
                .value(response -> {
                    assertThat(response.getIdCategoria()).isEqualTo(createdCategoriaId.get());
                    assertThat(response.getNome()).isEqualTo(nome);
                    assertThat(response.getDescricao()).isEqualTo("Serviços de segurança");
                });
    }

    @Test
    void findById_shouldReturn404_whenNotExists() {
        webTestClient.get()
                .uri("/v1/categorias/{id}", 999999)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.status").isEqualTo(404)
                .jsonPath("$.error").isEqualTo("Not Found")
                .jsonPath("$.message").isEqualTo("Categoria não encontrada com id: 999999");
    }

    @Test
    void findAll_shouldReturnListOfCategorias() {
        String nome1 = uniqueNome("Categoria A");
        String nome2 = uniqueNome("Categoria B");

        webTestClient.post()
                .uri("/v1/categorias")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(createValidRequest(nome1, "Descricao A"))
                .exchange()
                .expectStatus().isCreated();

        webTestClient.post()
                .uri("/v1/categorias")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(createValidRequest(nome2, "Descricao B"))
                .exchange()
                .expectStatus().isCreated();

        webTestClient.get()
                .uri("/v1/categorias")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(CategoriaResponse.class)
                .hasSize(2)
                .value(list -> {
                    assertThat(list).extracting(CategoriaResponse::getNome)
                            .containsExactlyInAnyOrder(nome1, nome2);
                });
    }

    @Test
    void update_shouldUpdateCategoriaAndReturn200() {
        String nome = uniqueNome("Jardinagem");
        CategoriaRequest request = createValidRequest(nome, "Serviços de jardinagem");
        webTestClient.post()
                .uri("/v1/categorias")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(CategoriaResponse.class)
                .value(response -> createdCategoriaId.set(response.getIdCategoria()));

        String novoNome = uniqueNome("Jardinagem Atualizada");
        CategoriaRequest updateRequest = createValidRequest(novoNome, "Serviços de jardinagem e paisagismo");

        webTestClient.put()
                .uri("/v1/categorias/{id}", createdCategoriaId.get())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(updateRequest)
                .exchange()
                .expectStatus().isOk()
                .expectBody(CategoriaResponse.class)
                .value(response -> {
                    assertThat(response.getIdCategoria()).isEqualTo(createdCategoriaId.get());
                    assertThat(response.getNome()).isEqualTo(novoNome);
                    assertThat(response.getDescricao()).isEqualTo("Serviços de jardinagem e paisagismo");
                });
    }

    @Test
    void update_withDuplicateNome_shouldReturn400() {
        String nome1 = uniqueNome("Categoria Original");
        webTestClient.post()
                .uri("/v1/categorias")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(createValidRequest(nome1, "Desc 1"))
                .exchange()
                .expectStatus().isCreated();

        String nome2 = uniqueNome("Outra Categoria");
        AtomicInteger id2 = new AtomicInteger();
        webTestClient.post()
                .uri("/v1/categorias")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(createValidRequest(nome2, "Desc 2"))
                .exchange()
                .expectStatus().isCreated()
                .expectBody(CategoriaResponse.class)
                .value(response -> id2.set(response.getIdCategoria()));

        CategoriaRequest updateRequest = createValidRequest(nome1, "Desc 2 Atualizada");

        webTestClient.put()
                .uri("/v1/categorias/{id}", id2.get())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(updateRequest)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.status").isEqualTo(400)
                .jsonPath("$.error").isEqualTo("Bad Request")
                .jsonPath("$.message").isEqualTo("Categoria já cadastrada com o nome: " + nome1);
    }

    @Test
    void update_shouldReturn404_whenNotExists() {
        webTestClient.put()
                .uri("/v1/categorias/{id}", 999999)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(createValidRequest(uniqueNome("Inexistente"), "Desc"))
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.status").isEqualTo(404)
                .jsonPath("$.error").isEqualTo("Not Found")
                .jsonPath("$.message").isEqualTo("Categoria não encontrada com id: 999999");
    }

    @Test
    void delete_shouldDeleteCategoriaAndReturn204() {
        String nome = uniqueNome("Pintura");
        CategoriaRequest request = createValidRequest(nome, "Serviços de pintura");
        webTestClient.post()
                .uri("/v1/categorias")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(CategoriaResponse.class)
                .value(response -> createdCategoriaId.set(response.getIdCategoria()));

        webTestClient.delete()
                .uri("/v1/categorias/{id}", createdCategoriaId.get())
                .exchange()
                .expectStatus().isNoContent();

        webTestClient.get()
                .uri("/v1/categorias/{id}", createdCategoriaId.get())
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void delete_shouldReturn404_whenNotExists() {
        webTestClient.delete()
                .uri("/v1/categorias/{id}", 999999)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.status").isEqualTo(404)
                .jsonPath("$.error").isEqualTo("Not Found")
                .jsonPath("$.message").isEqualTo("Categoria não encontrada com id: 999999");
    }

    private CategoriaRequest createValidRequest(String nome, String descricao) {
        CategoriaRequest request = new CategoriaRequest();
        request.setNome(nome);
        request.setDescricao(descricao);
        return request;
    }
}