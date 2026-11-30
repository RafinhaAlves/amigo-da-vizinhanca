package com.amigodavizinhanca.api;

import com.amigodavizinhanca.api.database.model.CategoriaEntity;
import com.amigodavizinhanca.api.database.model.EquipeManutencaoEntity;
import com.amigodavizinhanca.api.database.model.MoradorEntity;
import com.amigodavizinhanca.api.database.model.OcorrenciaEntity;
import com.amigodavizinhanca.api.database.model.PrioridadeAtribuicao;
import com.amigodavizinhanca.api.database.model.StatusEquipe;
import com.amigodavizinhanca.api.database.model.StatusOcorrencia;
import com.amigodavizinhanca.api.database.repository.iCategoriaRepository;
import com.amigodavizinhanca.api.database.repository.iEquipeManutencaoRepository;
import com.amigodavizinhanca.api.database.repository.iMoradorRepository;
import com.amigodavizinhanca.api.database.repository.iOcorrenciaRepository;
import com.amigodavizinhanca.api.dto.Ocorrencia.OcorrenciaRequest;
import com.amigodavizinhanca.api.dto.Ocorrencia.OcorrenciaResponse;
import com.amigodavizinhanca.api.dto.Ocorrencia.OcorrenciaFinalizarRequest;
import com.amigodavizinhanca.api.dto.Ocorrencia.OcorrenciaAtribuicaoEquipeRequest;
import com.amigodavizinhanca.api.dto.Ocorrencia.OcorrenciaUpdateStatusRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class OcorrenciaControllerIntegrationTest {

    @LocalServerPort
    private int port;

    private WebTestClient webTestClient;

    @Autowired
    private iMoradorRepository moradorRepository;

    @Autowired
    private iCategoriaRepository categoriaRepository;

    @Autowired
    private iEquipeManutencaoRepository equipeManutencaoRepository;

    @Autowired
    private iOcorrenciaRepository ocorrenciaRepository;

    private MoradorEntity morador;
    private CategoriaEntity categoria;
    private EquipeManutencaoEntity equipe;
    private OcorrenciaEntity ocorrencia;

    @BeforeEach
    void setUp() {
        this.webTestClient = WebTestClient.bindToServer()
                .baseUrl("http://localhost:" + port)
                .build();

        // Create morador
        morador = MoradorEntity.builder()
                .nome("João Silva")
                .email("joao@test.com")
                .senha("senha123")
                .telefone("11999999999")
                .cep("01234567")
                .municipio("São Paulo")
                .logradouro("Rua Teste")
                .rua("Rua Teste")
                .numero("123")
                .complemento("Apto 45")
                .build();
        morador = moradorRepository.save(morador);

        // Create categoria
        categoria = CategoriaEntity.builder()
                .nome("Hidráulica")
                .descricao("Problemas hidráulicos")
                .build();
        categoria = categoriaRepository.save(categoria);

        // Create equipe
        equipe = EquipeManutencaoEntity.builder()
                .nomeEquipe("Equipe Hidráulica")
                .tipoServico("Hidráulica")
                .telefoneContato("1133334444")
                .statusEquipe(StatusEquipe.ATIVA)
                .build();
        equipe = equipeManutencaoRepository.save(equipe);

        // Create ocorrencia
        ocorrencia = OcorrenciaEntity.builder()
                .titulo("Vazamento na cozinha")
                .descricao("Vazamento na pia da cozinha")
                .enderecoProblema("Rua Teste, 123")
                .morador(morador)
                .categoria(categoria)
                .dataRegistro(LocalDateTime.now())
                .status(StatusOcorrencia.PENDENTE)
                .build();
        ocorrencia = ocorrenciaRepository.save(ocorrencia);
    }

    @Test
    void create_shouldReturnCreatedOcorrencia() {
        OcorrenciaRequest request = OcorrenciaRequest.builder()
                .titulo("Novo vazamento")
                .descricao("Vazamento no banheiro")
                .idCategoria(categoria.getIdCategoria())
                .idMorador(morador.getIdMorador())
                .enderecoProblema("Rua Nova, 456")
                .build();

        webTestClient.post()
                .uri("/v1/ocorrencias")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(OcorrenciaResponse.class)
                .value(response -> {
                    assertThat(response.getIdOcorrencia()).isNotNull();
                    assertThat(response.getTitulo()).isEqualTo("Novo vazamento");
                    assertThat(response.getStatus()).isEqualTo("Pendente");
                    assertThat(response.getIdMorador()).isEqualTo(morador.getIdMorador());
                    assertThat(response.getIdCategoria()).isEqualTo(categoria.getIdCategoria());
                });
    }

    @Test
    void create_shouldReturn404WhenMoradorNotFound() {
        OcorrenciaRequest request = OcorrenciaRequest.builder()
                .titulo("Novo vazamento")
                .descricao("Vazamento no banheiro")
                .idCategoria(categoria.getIdCategoria())
                .idMorador(99999)
                .enderecoProblema("Rua Nova, 456")
                .build();

        webTestClient.post()
                .uri("/v1/ocorrencias")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.message").value(containsString("Morador não encontrado"));
    }

    @Test
    void create_shouldReturn404WhenCategoriaNotFound() {
        OcorrenciaRequest request = OcorrenciaRequest.builder()
                .titulo("Novo vazamento")
                .descricao("Vazamento no banheiro")
                .idCategoria(99999)
                .idMorador(morador.getIdMorador())
                .enderecoProblema("Rua Nova, 456")
                .build();

        webTestClient.post()
                .uri("/v1/ocorrencias")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.message").value(containsString("Categoria não encontrada"));
    }

    @Test
    void findAll_shouldReturnPagedOcorrencias() {
        webTestClient.get()
                .uri(uriBuilder -> uriBuilder.path("/v1/ocorrencias")
                        .queryParam("page", 0)
                        .queryParam("size", 10)
                        .build())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content").isArray()
                .jsonPath("$.content[0].titulo").isEqualTo("Vazamento na cozinha")
                .jsonPath("$.totalElements").isEqualTo(1);
    }

    @Test
    void findAll_shouldFilterByStatus() {
        webTestClient.get()
                .uri(uriBuilder -> uriBuilder.path("/v1/ocorrencias")
                        .queryParam("status", "PENDENTE")
                        .queryParam("page", 0)
                        .queryParam("size", 10)
                        .build())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content").value(hasSize(1));

        webTestClient.get()
                .uri(uriBuilder -> uriBuilder.path("/v1/ocorrencias")
                        .queryParam("status", "CONCLUIDO")
                        .queryParam("page", 0)
                        .queryParam("size", 10)
                        .build())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content").value(hasSize(0));
    }

    @Test
    void findAll_shouldFilterByCategoria() {
        webTestClient.get()
                .uri(uriBuilder -> uriBuilder.path("/v1/ocorrencias")
                        .queryParam("idCategoria", String.valueOf(categoria.getIdCategoria()))
                        .queryParam("page", 0)
                        .queryParam("size", 10)
                        .build())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content").value(hasSize(1));

        webTestClient.get()
                .uri(uriBuilder -> uriBuilder.path("/v1/ocorrencias")
                        .queryParam("idCategoria", "99999")
                        .queryParam("page", 0)
                        .queryParam("size", 10)
                        .build())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content").value(hasSize(0));
    }

    @Test
    void findAll_shouldFilterByMorador() {
        webTestClient.get()
                .uri(uriBuilder -> uriBuilder.path("/v1/ocorrencias")
                        .queryParam("idMorador", String.valueOf(morador.getIdMorador()))
                        .queryParam("page", 0)
                        .queryParam("size", 10)
                        .build())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content").value(hasSize(1));

        webTestClient.get()
                .uri(uriBuilder -> uriBuilder.path("/v1/ocorrencias")
                        .queryParam("idMorador", "99999")
                        .queryParam("page", 0)
                        .queryParam("size", 10)
                        .build())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content").value(hasSize(0));
    }

    @Test
    void findById_shouldReturnOcorrencia() {
        webTestClient.get()
                .uri("/v1/ocorrencias/{id}", ocorrencia.getIdOcorrencia())
                .exchange()
                .expectStatus().isOk()
                .expectBody(OcorrenciaResponse.class)
                .value(response -> {
                    assertThat(response.getIdOcorrencia()).isEqualTo(ocorrencia.getIdOcorrencia());
                    assertThat(response.getTitulo()).isEqualTo("Vazamento na cozinha");
                    assertThat(response.getStatus()).isEqualTo("Pendente");
                    assertThat(response.getNomeMorador()).isEqualTo("João Silva");
                    assertThat(response.getNomeCategoria()).isEqualTo("Hidráulica");
                });
    }

    @Test
    void findById_shouldReturn404WhenNotFound() {
        webTestClient.get()
                .uri("/v1/ocorrencias/{id}", 99999)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.message").value(containsString("Ocorrência não encontrada"));
    }

    @Test
    void updateStatus_shouldUpdateStatus() {
        OcorrenciaUpdateStatusRequest request = OcorrenciaUpdateStatusRequest.builder()
                .status("EM_ANDAMENTO")
                .build();

        webTestClient.patch()
                .uri("/v1/ocorrencias/{id}/status", ocorrencia.getIdOcorrencia())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody(OcorrenciaResponse.class)
                .value(response -> {
                    assertThat(response.getIdOcorrencia()).isEqualTo(ocorrencia.getIdOcorrencia());
                    assertThat(response.getStatus()).isEqualTo("Em Andamento");
                });
    }

    @Test
    void updateStatus_shouldReturn400WhenInvalidStatus() {
        OcorrenciaUpdateStatusRequest request = OcorrenciaUpdateStatusRequest.builder()
                .status("INVALIDO")
                .build();

        webTestClient.patch()
                .uri("/v1/ocorrencias/{id}/status", ocorrencia.getIdOcorrencia())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.message").value(containsString("Status inválido"));
    }

    @Test
    void updateStatus_shouldReturn400WhenOcorrenciaAlreadyConcluido() {
        // Finalize first
        ocorrencia.setStatus(StatusOcorrencia.CONCLUIDO);
        ocorrenciaRepository.save(ocorrencia);

        OcorrenciaUpdateStatusRequest request = OcorrenciaUpdateStatusRequest.builder()
                .status("PENDENTE")
                .build();

        webTestClient.patch()
                .uri("/v1/ocorrencias/{id}/status", ocorrencia.getIdOcorrencia())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.message").value(containsString("Não é possível alterar status"));
    }

    @Test
    void finalizar_shouldFinalizeOcorrencia() {
        OcorrenciaFinalizarRequest request = OcorrenciaFinalizarRequest.builder()
                .solucaoDescricao("Trocada a torneira e vedado o vazamento")
                .build();

        webTestClient.post()
                .uri("/v1/ocorrencias/{id}/finalizar", ocorrencia.getIdOcorrencia())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody(OcorrenciaResponse.class)
                .value(response -> {
                    assertThat(response.getIdOcorrencia()).isEqualTo(ocorrencia.getIdOcorrencia());
                    assertThat(response.getStatus()).isEqualTo("Concluído");
                    assertThat(response.getSolucaoDescricao()).isEqualTo("Trocada a torneira e vedado o vazamento");
                    assertThat(response.getConclusaoData()).isNotNull();
                });
    }

    @Test
    void finalizar_shouldReturn400WhenSolucaoDescricaoBlank() {
        OcorrenciaFinalizarRequest request = OcorrenciaFinalizarRequest.builder()
                .solucaoDescricao("")
                .build();

        webTestClient.post()
                .uri("/v1/ocorrencias/{id}/finalizar", ocorrencia.getIdOcorrencia())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.validationErrors.solucaoDescricao").value(containsString("Descrição da solução é obrigatória"));
    }

    @Test
    void finalizar_shouldReturn400WhenOcorrenciaAlreadyConcluido() {
        ocorrencia.setStatus(StatusOcorrencia.CONCLUIDO);
        ocorrenciaRepository.save(ocorrencia);

        OcorrenciaFinalizarRequest request = OcorrenciaFinalizarRequest.builder()
                .solucaoDescricao("Solução")
                .build();

        webTestClient.post()
                .uri("/v1/ocorrencias/{id}/finalizar", ocorrencia.getIdOcorrencia())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.message").value(containsString("Não é possível finalizar ocorrência"));
    }

    @Test
    void atribuirEquipe_shouldAssignEquipeAndUpdateStatus() {
        OcorrenciaAtribuicaoEquipeRequest request = OcorrenciaAtribuicaoEquipeRequest.builder()
                .idEquipe(equipe.getIdEquipeManutencao())
                .prazoEstimado(LocalDateTime.now().plusDays(5))
                .prioridade("ALTA")
                .build();

        webTestClient.post()
                .uri("/v1/ocorrencias/{id}/equipes", ocorrencia.getIdOcorrencia())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody(OcorrenciaResponse.class)
                .value(response -> {
                    assertThat(response.getIdOcorrencia()).isEqualTo(ocorrencia.getIdOcorrencia());
                    assertThat(response.getStatus()).isEqualTo("Em Andamento");
                });
    }

    @Test
    void atribuirEquipe_shouldReturn404WhenEquipeNotFound() {
        OcorrenciaAtribuicaoEquipeRequest request = OcorrenciaAtribuicaoEquipeRequest.builder()
                .idEquipe(99999)
                .prioridade("ALTA")
                .build();

        webTestClient.post()
                .uri("/v1/ocorrencias/{id}/equipes", ocorrencia.getIdOcorrencia())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.message").value(containsString("Equipe não encontrada"));
    }

    @Test
    void atribuirEquipe_shouldReturn400WhenEquipeAlreadyAssigned() {
        // First assignment
        OcorrenciaAtribuicaoEquipeRequest request = OcorrenciaAtribuicaoEquipeRequest.builder()
                .idEquipe(equipe.getIdEquipeManutencao())
                .prioridade("ALTA")
                .build();

        webTestClient.post()
                .uri("/v1/ocorrencias/{id}/equipes", ocorrencia.getIdOcorrencia())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk();

        // Second assignment should fail
        webTestClient.post()
                .uri("/v1/ocorrencias/{id}/equipes", ocorrencia.getIdOcorrencia())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.message").value(containsString("já está atribuída"));
    }

    @Test
    void getTotalOcorrenciasPorMorador_shouldReturnCount() {
        webTestClient.get()
                .uri("/v1/ocorrencias/morador/{idMorador}/total", morador.getIdMorador())
                .exchange()
                .expectStatus().isOk()
                .expectBody(Integer.class)
                .value(count -> assertThat(count).isEqualTo(1));
    }

    @Test
    void getTotalOcorrenciasPorMorador_shouldReturn404WhenMoradorNotFound() {
        webTestClient.get()
                .uri("/v1/ocorrencias/morador/{idMorador}/total", 99999)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.message").value(containsString("Morador não encontrado"));
    }
}