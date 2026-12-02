package com.amigodavizinhanca.api;

import com.amigodavizinhanca.api.database.model.EquipeManutencaoEntity;
import com.amigodavizinhanca.api.database.model.EquipeOcorrenciaEntity;
import com.amigodavizinhanca.api.database.model.MoradorEntity;
import com.amigodavizinhanca.api.database.model.OcorrenciaEntity;
import com.amigodavizinhanca.api.database.model.PrioridadeAtribuicao;
import com.amigodavizinhanca.api.database.model.StatusEquipe;
import com.amigodavizinhanca.api.database.model.StatusOcorrencia;
import com.amigodavizinhanca.api.database.model.CategoriaEntity;
import com.amigodavizinhanca.api.database.repository.iEquipeManutencaoRepository;
import com.amigodavizinhanca.api.database.repository.iEquipeOcorrenciaRepository;
import com.amigodavizinhanca.api.database.repository.iMoradorRepository;
import com.amigodavizinhanca.api.database.repository.iCategoriaRepository;
import com.amigodavizinhanca.api.database.repository.iOcorrenciaRepository;
import com.amigodavizinhanca.api.dto.EquipeOcorrencia.EquipeOcorrenciaRequest;
import com.amigodavizinhanca.api.dto.EquipeOcorrencia.EquipeOcorrenciaResponse;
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
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class EquipeOcorrenciaControllerIntegrationTest {

    @LocalServerPort
    private int port;

    private WebTestClient webTestClient;

    @Autowired
    private JwtEncoder jwtEncoder;

    @Autowired
    private iOcorrenciaRepository ocorrenciaRepository;

    @Autowired
    private iEquipeManutencaoRepository equipeManutencaoRepository;

    @Autowired
    private iEquipeOcorrenciaRepository equipeOcorrenciaRepository;

    @Autowired
    private iMoradorRepository moradorRepository;

    @Autowired
    private iCategoriaRepository categoriaRepository;

    private OcorrenciaEntity ocorrencia;
    private EquipeManutencaoEntity equipe;

    @BeforeEach
    void setUp() {
        this.webTestClient = AuthenticatedTestClient.create(port, jwtEncoder);

        // Create morador
        MoradorEntity morador = MoradorEntity.builder()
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
        CategoriaEntity categoria = CategoriaEntity.builder()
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
    void atribuir_shouldAssignEquipeAndUpdateStatus() {
        EquipeOcorrenciaRequest request = EquipeOcorrenciaRequest.builder()
                .idOcorrencia(ocorrencia.getIdOcorrencia())
                .idEquipe(equipe.getIdEquipeManutencao())
                .dataAtribuicao(LocalDateTime.now())
                .prazoEstimado(LocalDate.now().plusDays(5))
                .prioridadeAtribuicao("ALTA")
                .build();

        webTestClient.post()
                .uri("/v1/ocorrencias/{idOcorrencia}/equipes", ocorrencia.getIdOcorrencia())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(EquipeOcorrenciaResponse.class)
                .value(response -> {
                    assertThat(response.getIdOcorrencia()).isEqualTo(ocorrencia.getIdOcorrencia());
                    assertThat(response.getIdEquipe()).isEqualTo(equipe.getIdEquipeManutencao());
                    assertThat(response.getPrioridadeAtribuicao()).isEqualTo(PrioridadeAtribuicao.ALTA);
                });

        // Verify ocorrencia status changed to EM_ANDAMENTO
        var updatedOcorrencia = ocorrenciaRepository.findById(ocorrencia.getIdOcorrencia()).orElseThrow();
        assertThat(updatedOcorrencia.getStatus()).isEqualTo(StatusOcorrencia.EM_ANDAMENTO);
    }

    @Test
    void atribuir_shouldReturn404WhenOcorrenciaNotFound() {
        EquipeOcorrenciaRequest request = EquipeOcorrenciaRequest.builder()
                .idOcorrencia(99999)
                .idEquipe(equipe.getIdEquipeManutencao())
                .dataAtribuicao(LocalDateTime.now())
                .prazoEstimado(LocalDate.now().plusDays(5))
                .prioridadeAtribuicao("ALTA")
                .build();

        webTestClient.post()
                .uri("/v1/ocorrencias/{idOcorrencia}/equipes", 99999)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.message").value((String value) -> assertThat(value).contains("Ocorrência não encontrada"));
    }

    @Test
    void atribuir_shouldReturn404WhenEquipeNotFound() {
        EquipeOcorrenciaRequest request = EquipeOcorrenciaRequest.builder()
                .idOcorrencia(ocorrencia.getIdOcorrencia())
                .idEquipe(99999)
                .dataAtribuicao(LocalDateTime.now())
                .prazoEstimado(LocalDate.now().plusDays(5))
                .prioridadeAtribuicao("ALTA")
                .build();

        webTestClient.post()
                .uri("/v1/ocorrencias/{idOcorrencia}/equipes", ocorrencia.getIdOcorrencia())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.message").value((String value) -> assertThat(value).contains("Equipe não encontrada"));
    }

    @Test
    void atribuir_shouldReturn400WhenEquipeInativa() {
        equipe.setStatusEquipe(StatusEquipe.INATIVA);
        equipeManutencaoRepository.save(equipe);

        EquipeOcorrenciaRequest request = EquipeOcorrenciaRequest.builder()
                .idOcorrencia(ocorrencia.getIdOcorrencia())
                .idEquipe(equipe.getIdEquipeManutencao())
                .dataAtribuicao(LocalDateTime.now())
                .prazoEstimado(LocalDate.now().plusDays(5))
                .prioridadeAtribuicao("ALTA")
                .build();

        webTestClient.post()
                .uri("/v1/ocorrencias/{idOcorrencia}/equipes", ocorrencia.getIdOcorrencia())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.message").value((String value) -> assertThat(value).contains("Não é possível atribuir uma equipe inativa"));
    }

    @Test
    void atribuir_shouldReturn400WhenEquipeAlreadyAssigned() {
        // First assignment
        EquipeOcorrenciaRequest request = EquipeOcorrenciaRequest.builder()
                .idOcorrencia(ocorrencia.getIdOcorrencia())
                .idEquipe(equipe.getIdEquipeManutencao())
                .dataAtribuicao(LocalDateTime.now())
                .prazoEstimado(LocalDate.now().plusDays(5))
                .prioridadeAtribuicao("ALTA")
                .build();

        webTestClient.post()
                .uri("/v1/ocorrencias/{idOcorrencia}/equipes", ocorrencia.getIdOcorrencia())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated();

        // Second assignment should fail
        webTestClient.post()
                .uri("/v1/ocorrencias/{idOcorrencia}/equipes", ocorrencia.getIdOcorrencia())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.message").value((String value) -> assertThat(value).contains("já está atribuída"));
    }

    @Test
    void atribuir_shouldReturn400WhenInvalidPrioridade() {
        EquipeOcorrenciaRequest request = EquipeOcorrenciaRequest.builder()
                .idOcorrencia(ocorrencia.getIdOcorrencia())
                .idEquipe(equipe.getIdEquipeManutencao())
                .dataAtribuicao(LocalDateTime.now())
                .prazoEstimado(LocalDate.now().plusDays(5))
                .prioridadeAtribuicao("INVALIDA")
                .build();

        webTestClient.post()
                .uri("/v1/ocorrencias/{idOcorrencia}/equipes", ocorrencia.getIdOcorrencia())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.message").value((String value) -> assertThat(value).contains("Prioridade inválida"));
    }

    @Test
    void atribuir_shouldReturn400WhenPrazoEstimadoInPast() {
        EquipeOcorrenciaRequest request = EquipeOcorrenciaRequest.builder()
                .idOcorrencia(ocorrencia.getIdOcorrencia())
                .idEquipe(equipe.getIdEquipeManutencao())
                .dataAtribuicao(LocalDateTime.now())
                .prazoEstimado(LocalDate.now().minusDays(1))
                .prioridadeAtribuicao("ALTA")
                .build();

        webTestClient.post()
                .uri("/v1/ocorrencias/{idOcorrencia}/equipes", ocorrencia.getIdOcorrencia())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.message").value((String value) -> assertThat(value).contains("Prazo estimado não pode ser anterior à data atual"));
    }

    @Test
    void listarPorOcorrencia_shouldReturnAssignments() {
        // First create an assignment
        EquipeOcorrenciaEntity atribuicao = EquipeOcorrenciaEntity.builder()
                .idOcorrencia(ocorrencia.getIdOcorrencia())
                .idEquipe(equipe.getIdEquipeManutencao())
                .ocorrencia(ocorrencia)
                .equipe(equipe)
                .dataAtribuicao(LocalDateTime.now())
                .prazoEstimado(LocalDate.now().plusDays(5))
                .prioridadeAtribuicao(PrioridadeAtribuicao.ALTA)
                .build();
        equipeOcorrenciaRepository.save(atribuicao);

        webTestClient.get()
                .uri("/v1/ocorrencias/{idOcorrencia}/equipes", ocorrencia.getIdOcorrencia())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$").value((java.util.List<?> value) -> assertThat(value).hasSize(1))
                .jsonPath("$[0].idEquipe").isEqualTo(equipe.getIdEquipeManutencao());
    }

    @Test
    void listarPorOcorrencia_shouldReturn404WhenOcorrenciaNotFound() {
        webTestClient.get()
                .uri("/v1/ocorrencias/{idOcorrencia}/equipes", 99999)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.message").value((String value) -> assertThat(value).contains("Ocorrência não encontrada"));
    }

    @Test
    void removerAtribuicao_shouldRemoveAssignment() {
        // First create an assignment
        EquipeOcorrenciaEntity atribuicao = EquipeOcorrenciaEntity.builder()
                .idOcorrencia(ocorrencia.getIdOcorrencia())
                .idEquipe(equipe.getIdEquipeManutencao())
                .ocorrencia(ocorrencia)
                .equipe(equipe)
                .dataAtribuicao(LocalDateTime.now())
                .prazoEstimado(LocalDate.now().plusDays(5))
                .prioridadeAtribuicao(PrioridadeAtribuicao.ALTA)
                .build();
        equipeOcorrenciaRepository.save(atribuicao);

        webTestClient.delete()
                .uri("/v1/ocorrencias/{idOcorrencia}/equipes/{idEquipe}", ocorrencia.getIdOcorrencia(), equipe.getIdEquipeManutencao())
                .exchange()
                .expectStatus().isNoContent();

        webTestClient.get()
                .uri("/v1/ocorrencias/{idOcorrencia}/equipes", ocorrencia.getIdOcorrencia())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$").value((java.util.List<?> value) -> assertThat(value).isEmpty());
    }

    @Test
    void removerAtribuicao_shouldReturn404WhenNotFound() {
        webTestClient.delete()
                .uri("/v1/ocorrencias/{idOcorrencia}/equipes/{idEquipe}", ocorrencia.getIdOcorrencia(), 99999)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.message").value((String value) -> assertThat(value).contains("Atribuição não encontrada"));
    }
}