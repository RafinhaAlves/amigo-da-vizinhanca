package com.amigodavizinhanca.api;

import com.amigodavizinhanca.api.database.model.EquipeManutencaoEntity;
import com.amigodavizinhanca.api.database.model.StatusEquipe;
import com.amigodavizinhanca.api.database.repository.iEquipeManutencaoRepository;
import com.amigodavizinhanca.api.dto.Equipe.EquipeRequest;
import com.amigodavizinhanca.api.dto.Equipe.EquipeResponse;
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

import static org.assertj.core.api.Assertions.assertThat;
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class EquipeManutencaoControllerIntegrationTest {

    @LocalServerPort
    private int port;

    private WebTestClient webTestClient;

    @Autowired
    private JwtEncoder jwtEncoder;

    @Autowired
    private iEquipeManutencaoRepository equipeManutencaoRepository;

    private EquipeManutencaoEntity equipe;

    @BeforeEach
    void setUp() {
        this.webTestClient = AuthenticatedTestClient.create(port, jwtEncoder);

        // Create equipe
        equipe = EquipeManutencaoEntity.builder()
                .nomeEquipe("Equipe Hidráulica")
                .tipoServico("Hidráulica")
                .telefoneContato("1133334444")
                .statusEquipe(StatusEquipe.ATIVA)
                .build();
        equipe = equipeManutencaoRepository.save(equipe);
    }

    @Test
    void create_shouldReturnCreatedEquipe() {
        EquipeRequest request = EquipeRequest.builder()
                .nomeEquipe("Equipe Elétrica")
                .tipoServico("Elétrica")
                .telefoneContato("1122223333")
                .build();

        webTestClient.post()
                .uri("/v1/equipes")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(EquipeResponse.class)
                .value(response -> {
                    assertThat(response.getIdEquipeManutencao()).isNotNull();
                    assertThat(response.getNomeEquipe()).isEqualTo("Equipe Elétrica");
                    assertThat(response.getTipoServico()).isEqualTo("Elétrica");
                    assertThat(response.getTelefoneContato()).isEqualTo("1122223333");
                    assertThat(response.getStatusEquipe()).isEqualTo(StatusEquipe.ATIVA);
                });
    }

    @Test
    void create_shouldReturn409WhenDuplicateNomeAndTipo() {
        EquipeRequest request = EquipeRequest.builder()
                .nomeEquipe("Equipe Hidráulica")
                .tipoServico("Hidráulica")
                .telefoneContato("1122223333")
                .build();

        webTestClient.post()
                .uri("/v1/equipes")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isEqualTo(409)
                .expectBody()
                .jsonPath("$.message").value((String value) -> assertThat(value).contains("Já existe uma equipe com este nome e tipo de serviço"));
    }

    @Test
    void create_shouldReturn400WhenValidationFails() {
        EquipeRequest request = EquipeRequest.builder()
                .nomeEquipe("")
                .tipoServico("")
                .telefoneContato("abc")
                .build();

        webTestClient.post()
                .uri("/v1/equipes")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.validationErrors.nomeEquipe").exists()
                .jsonPath("$.validationErrors.tipoServico").exists()
                .jsonPath("$.validationErrors.telefoneContato").exists();
    }

    @Test
    void findAll_shouldReturnAllEquipes() {
        webTestClient.get()
                .uri("/v1/equipes")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$").value((java.util.List<?> value) -> assertThat(value).hasSize(1))
                .jsonPath("$[0].nomeEquipe").isEqualTo("Equipe Hidráulica");
    }

    @Test
    void findAtivas_shouldReturnOnlyAtivas() {
        // Create inactive equipe
        EquipeManutencaoEntity inativa = EquipeManutencaoEntity.builder()
                .nomeEquipe("Equipe Inativa")
                .tipoServico("Geral")
                .telefoneContato("1144445555")
                .statusEquipe(StatusEquipe.INATIVA)
                .build();
        equipeManutencaoRepository.save(inativa);

        webTestClient.get()
                .uri("/v1/equipes/ativas")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$").value((java.util.List<?> value) -> assertThat(value).hasSize(1))
                .jsonPath("$[0].nomeEquipe").isEqualTo("Equipe Hidráulica");
    }

    @Test
    void findByStatus_shouldFilterCorrectly() {
        webTestClient.get()
                .uri("/v1/equipes/status/ATIVA")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$").value((java.util.List<?> value) -> assertThat(value).hasSize(1));

        webTestClient.get()
                .uri("/v1/equipes/status/INATIVA")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$").value((java.util.List<?> value) -> assertThat(value).isEmpty());
    }

    @Test
    void findById_shouldReturnEquipe() {
        webTestClient.get()
                .uri("/v1/equipes/{id}", equipe.getIdEquipeManutencao())
                .exchange()
                .expectStatus().isOk()
                .expectBody(EquipeResponse.class)
                .value(response -> {
                    assertThat(response.getIdEquipeManutencao()).isEqualTo(equipe.getIdEquipeManutencao());
                    assertThat(response.getNomeEquipe()).isEqualTo("Equipe Hidráulica");
                    assertThat(response.getStatusEquipe()).isEqualTo(StatusEquipe.ATIVA);
                });
    }

    @Test
    void findById_shouldReturn404WhenNotFound() {
        webTestClient.get()
                .uri("/v1/equipes/{id}", 99999)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.message").value((String value) -> assertThat(value).contains("Equipe não encontrada"));
    }

    @Test
    void update_shouldUpdateEquipe() {
        EquipeRequest request = EquipeRequest.builder()
                .nomeEquipe("Equipe Hidráulica Atualizada")
                .tipoServico("Hidráulica")
                .telefoneContato("11999999999")
                .build();

        webTestClient.put()
                .uri("/v1/equipes/{id}", equipe.getIdEquipeManutencao())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody(EquipeResponse.class)
                .value(response -> {
                    assertThat(response.getIdEquipeManutencao()).isEqualTo(equipe.getIdEquipeManutencao());
                    assertThat(response.getNomeEquipe()).isEqualTo("Equipe Hidráulica Atualizada");
                    assertThat(response.getTelefoneContato()).isEqualTo("11999999999");
                });
    }

    @Test
    void update_shouldReturn409WhenDuplicateNomeAndTipo() {
        // Create another equipe
        EquipeManutencaoEntity outra = EquipeManutencaoEntity.builder()
                .nomeEquipe("Equipe Elétrica")
                .tipoServico("Elétrica")
                .telefoneContato("1122223333")
                .statusEquipe(StatusEquipe.ATIVA)
                .build();
        outra = equipeManutencaoRepository.save(outra);

        EquipeRequest request = EquipeRequest.builder()
                .nomeEquipe("Equipe Elétrica")
                .tipoServico("Elétrica")
                .telefoneContato("1133334444")
                .build();

        webTestClient.put()
                .uri("/v1/equipes/{id}", equipe.getIdEquipeManutencao())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isEqualTo(409)
                .expectBody()
                .jsonPath("$.message").value((String value) -> assertThat(value).contains("Já existe uma equipe com este nome e tipo de serviço"));
    }

    @Test
    void delete_shouldDeleteEquipe() {
        webTestClient.delete()
                .uri("/v1/equipes/{id}", equipe.getIdEquipeManutencao())
                .exchange()
                .expectStatus().isNoContent();

        webTestClient.get()
                .uri("/v1/equipes/{id}", equipe.getIdEquipeManutencao())
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void delete_shouldReturn400WhenHasAtendimentos() {
        // This would require setting up AtendimentoManutencaoEntity, which is not created yet
        // Skip for now - will be tested when Atendimento is implemented
    }

    @Test
    void ativar_shouldActivateEquipe() {
        // First inactivate
        equipe.setStatusEquipe(StatusEquipe.INATIVA);
        equipeManutencaoRepository.save(equipe);

        webTestClient.patch()
                .uri("/v1/equipes/{id}/ativar", equipe.getIdEquipeManutencao())
                .exchange()
                .expectStatus().isOk()
                .expectBody(EquipeResponse.class)
                .value(response -> {
                    assertThat(response.getStatusEquipe()).isEqualTo(StatusEquipe.ATIVA);
                });
    }

    @Test
    void inativar_shouldInactivateEquipe() {
        webTestClient.patch()
                .uri("/v1/equipes/{id}/inativar", equipe.getIdEquipeManutencao())
                .exchange()
                .expectStatus().isOk()
                .expectBody(EquipeResponse.class)
                .value(response -> {
                    assertThat(response.getStatusEquipe()).isEqualTo(StatusEquipe.INATIVA);
                });
    }
}