package com.amigodavizinhanca.api;

import com.amigodavizinhanca.api.database.model.AtendimentoManutencaoEntity;
import com.amigodavizinhanca.api.database.model.EquipeManutencaoEntity;
import com.amigodavizinhanca.api.database.model.MoradorEntity;
import com.amigodavizinhanca.api.database.model.OcorrenciaEntity;
import com.amigodavizinhanca.api.database.model.CategoriaEntity;
import com.amigodavizinhanca.api.database.model.StatusEquipe;
import com.amigodavizinhanca.api.database.model.StatusOcorrencia;
import com.amigodavizinhanca.api.database.repository.iAtendimentoManutencaoRepository;
import com.amigodavizinhanca.api.database.repository.iEquipeManutencaoRepository;
import com.amigodavizinhanca.api.database.repository.iMoradorRepository;
import com.amigodavizinhanca.api.database.repository.iCategoriaRepository;
import com.amigodavizinhanca.api.database.repository.iOcorrenciaRepository;
import com.amigodavizinhanca.api.dto.Atendimento.AtendimentoRequest;
import com.amigodavizinhanca.api.dto.Atendimento.AtendimentoResponse;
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
import java.time.LocalDateTime;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class AtendimentoManutencaoControllerIntegrationTest {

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
    private iAtendimentoManutencaoRepository atendimentoManutencaoRepository;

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
    void create_shouldReturnCreatedAtendimento() {
        AtendimentoRequest request = AtendimentoRequest.builder()
                .idOcorrencia(ocorrencia.getIdOcorrencia())
                .idEquipe(equipe.getIdEquipeManutencao())
                .dataAtendimento(LocalDateTime.now())
                .responsavel("João Técnico")
                .tipoAtividade("Reparo")
                .descricaoAtividade("Trocada torneira")
                .resultado("Vazamento resolvido")
                .build();

        webTestClient.post()
                .uri("/v1/atendimentos")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(AtendimentoResponse.class)
                .value(response -> {
                    assertThat(response.getIdAtendimentoManutencao()).isNotNull();
                    assertThat(response.getResponsavel()).isEqualTo("João Técnico");
                    assertThat(response.getTipoAtividade()).isEqualTo("Reparo");
                    assertThat(response.getIdOcorrencia()).isEqualTo(ocorrencia.getIdOcorrencia());
                    assertThat(response.getIdEquipe()).isEqualTo(equipe.getIdEquipeManutencao());
                });
    }

    @Test
    void create_shouldReturn404WhenOcorrenciaNotFound() {
        AtendimentoRequest request = AtendimentoRequest.builder()
                .idOcorrencia(99999)
                .idEquipe(equipe.getIdEquipeManutencao())
                .dataAtendimento(LocalDateTime.now())
                .responsavel("João Técnico")
                .tipoAtividade("Reparo")
                .descricaoAtividade("Trocada torneira")
                .resultado("Vazamento resolvido")
                .build();

        webTestClient.post()
                .uri("/v1/atendimentos")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.message").value((String value) -> assertThat(value).contains("Ocorrência não encontrada"));
    }

    @Test
    void create_shouldReturn404WhenEquipeNotFound() {
        AtendimentoRequest request = AtendimentoRequest.builder()
                .idOcorrencia(ocorrencia.getIdOcorrencia())
                .idEquipe(99999)
                .dataAtendimento(LocalDateTime.now())
                .responsavel("João Técnico")
                .tipoAtividade("Reparo")
                .descricaoAtividade("Trocada torneira")
                .resultado("Vazamento resolvido")
                .build();

        webTestClient.post()
                .uri("/v1/atendimentos")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.message").value((String value) -> assertThat(value).contains("Equipe não encontrada"));
    }

    @Test
    void create_shouldReturn400WhenEquipeInativa() {
        equipe.setStatusEquipe(StatusEquipe.INATIVA);
        equipeManutencaoRepository.save(equipe);

        AtendimentoRequest request = AtendimentoRequest.builder()
                .idOcorrencia(ocorrencia.getIdOcorrencia())
                .idEquipe(equipe.getIdEquipeManutencao())
                .dataAtendimento(LocalDateTime.now())
                .responsavel("João Técnico")
                .tipoAtividade("Reparo")
                .descricaoAtividade("Trocada torneira")
                .resultado("Vazamento resolvido")
                .build();

        webTestClient.post()
                .uri("/v1/atendimentos")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.message").value((String value) -> assertThat(value).contains("Não é possível criar atendimento para equipe inativa"));
    }

    @Test
    void findAll_shouldReturnAllAtendimentos() {
        // Create an atendimento
        AtendimentoManutencaoEntity atendimento = AtendimentoManutencaoEntity.builder()
                .ocorrencia(ocorrencia)
                .equipe(equipe)
                .dataAtendimento(LocalDateTime.now())
                .responsavel("João Técnico")
                .tipoAtividade("Reparo")
                .descricaoAtividade("Trocada torneira")
                .resultado("Vazamento resolvido")
                .build();
        atendimentoManutencaoRepository.save(atendimento);

        webTestClient.get()
                .uri("/v1/atendimentos")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$").value((java.util.List<?> value) -> assertThat(value).hasSize(1))
                .jsonPath("$[0].responsavel").isEqualTo("João Técnico");
    }

    @Test
    void findById_shouldReturnAtendimento() {
        AtendimentoManutencaoEntity atendimento = AtendimentoManutencaoEntity.builder()
                .ocorrencia(ocorrencia)
                .equipe(equipe)
                .dataAtendimento(LocalDateTime.now())
                .responsavel("João Técnico")
                .tipoAtividade("Reparo")
                .descricaoAtividade("Trocada torneira")
                .resultado("Vazamento resolvido")
                .build();
        AtendimentoManutencaoEntity atendimentoSalvo = atendimentoManutencaoRepository.save(atendimento);

        webTestClient.get()
                .uri("/v1/atendimentos/{id}", atendimentoSalvo.getIdAtendimentoManutencao())
                .exchange()
                .expectStatus().isOk()
                .expectBody(AtendimentoResponse.class)
                .value(response -> {
                    assertThat(response.getIdAtendimentoManutencao()).isEqualTo(atendimentoSalvo.getIdAtendimentoManutencao());
                    assertThat(response.getResponsavel()).isEqualTo("João Técnico");
                    assertThat(response.getTituloOcorrencia()).isEqualTo("Vazamento na cozinha");
                    assertThat(response.getNomeEquipe()).isEqualTo("Equipe Hidráulica");
                });
    }

    @Test
    void findById_shouldReturn404WhenNotFound() {
        webTestClient.get()
                .uri("/v1/atendimentos/{id}", 99999)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.message").value((String value) -> assertThat(value).contains("Atendimento não encontrado"));
    }

    @Test
    void findByOcorrencia_shouldReturnAtendimentos() {
        AtendimentoManutencaoEntity atendimento = AtendimentoManutencaoEntity.builder()
                .ocorrencia(ocorrencia)
                .equipe(equipe)
                .dataAtendimento(LocalDateTime.now())
                .responsavel("João Técnico")
                .tipoAtividade("Reparo")
                .descricaoAtividade("Trocada torneira")
                .resultado("Vazamento resolvido")
                .build();
        atendimentoManutencaoRepository.save(atendimento);

        webTestClient.get()
                .uri("/v1/atendimentos/ocorrencia/{idOcorrencia}", ocorrencia.getIdOcorrencia())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$").value((java.util.List<?> value) -> assertThat(value).hasSize(1))
                .jsonPath("$[0].idOcorrencia").isEqualTo(ocorrencia.getIdOcorrencia());
    }

    @Test
    void findByOcorrencia_shouldReturn404WhenOcorrenciaNotFound() {
        webTestClient.get()
                .uri("/v1/atendimentos/ocorrencia/{idOcorrencia}", 99999)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.message").value((String value) -> assertThat(value).contains("Ocorrência não encontrada"));
    }

    @Test
    void findByEquipe_shouldReturnAtendimentos() {
        AtendimentoManutencaoEntity atendimento = AtendimentoManutencaoEntity.builder()
                .ocorrencia(ocorrencia)
                .equipe(equipe)
                .dataAtendimento(LocalDateTime.now())
                .responsavel("João Técnico")
                .tipoAtividade("Reparo")
                .descricaoAtividade("Trocada torneira")
                .resultado("Vazamento resolvido")
                .build();
        atendimentoManutencaoRepository.save(atendimento);

        webTestClient.get()
                .uri("/v1/atendimentos/equipe/{idEquipe}", equipe.getIdEquipeManutencao())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$").value((java.util.List<?> value) -> assertThat(value).hasSize(1))
                .jsonPath("$[0].idEquipe").isEqualTo(equipe.getIdEquipeManutencao());
    }

    @Test
    void findByEquipe_shouldReturn404WhenEquipeNotFound() {
        webTestClient.get()
                .uri("/v1/atendimentos/equipe/{idEquipe}", 99999)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.message").value((String value) -> assertThat(value).contains("Equipe não encontrada"));
    }

    @Test
    void update_shouldUpdateAtendimento() {
        AtendimentoManutencaoEntity atendimento = AtendimentoManutencaoEntity.builder()
                .ocorrencia(ocorrencia)
                .equipe(equipe)
                .dataAtendimento(LocalDateTime.now())
                .responsavel("João Técnico")
                .tipoAtividade("Reparo")
                .descricaoAtividade("Trocada torneira")
                .resultado("Vazamento resolvido")
                .build();
        AtendimentoManutencaoEntity atendimentoSalvo = atendimentoManutencaoRepository.save(atendimento);

        AtendimentoRequest request = AtendimentoRequest.builder()
                .idOcorrencia(ocorrencia.getIdOcorrencia())
                .idEquipe(equipe.getIdEquipeManutencao())
                .dataAtendimento(LocalDateTime.now())
                .responsavel("Maria Técnica")
                .tipoAtividade("Manutenção Preventiva")
                .descricaoAtividade("Limpeza e inspeção")
                .resultado("Sistema ok")
                .build();

        webTestClient.put()
                .uri("/v1/atendimentos/{id}", atendimentoSalvo.getIdAtendimentoManutencao())
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody(AtendimentoResponse.class)
                .value(response -> {
                    assertThat(response.getIdAtendimentoManutencao()).isEqualTo(atendimentoSalvo.getIdAtendimentoManutencao());
                    assertThat(response.getResponsavel()).isEqualTo("Maria Técnica");
                    assertThat(response.getTipoAtividade()).isEqualTo("Manutenção Preventiva");
                    assertThat(response.getResultado()).isEqualTo("Sistema ok");
                });
    }

    @Test
    void delete_shouldDeleteAtendimento() {
        AtendimentoManutencaoEntity atendimento = AtendimentoManutencaoEntity.builder()
                .ocorrencia(ocorrencia)
                .equipe(equipe)
                .dataAtendimento(LocalDateTime.now())
                .responsavel("João Técnico")
                .tipoAtividade("Reparo")
                .descricaoAtividade("Trocada torneira")
                .resultado("Vazamento resolvido")
                .build();
        atendimento = atendimentoManutencaoRepository.save(atendimento);

        webTestClient.delete()
                .uri("/v1/atendimentos/{id}", atendimento.getIdAtendimentoManutencao())
                .exchange()
                .expectStatus().isNoContent();

        webTestClient.get()
                .uri("/v1/atendimentos/{id}", atendimento.getIdAtendimentoManutencao())
                .exchange()
                .expectStatus().isNotFound();
    }
}