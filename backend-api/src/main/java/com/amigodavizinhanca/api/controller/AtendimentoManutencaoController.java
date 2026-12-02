package com.amigodavizinhanca.api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.amigodavizinhanca.api.dto.Atendimento.AtendimentoRequest;
import com.amigodavizinhanca.api.dto.Atendimento.AtendimentoResponse;
import com.amigodavizinhanca.api.service.AtendimentoManutencaoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@Validated
@RequestMapping("/v1/atendimentos")
@RequiredArgsConstructor
@Tag(name = "Atendimentos", description = "Gestão de atendimentos de manutenção")
public class AtendimentoManutencaoController {

    private final AtendimentoManutencaoService atendimentoManutencaoService;

    @Operation(summary = "Criar novo atendimento",
            description = "Registra um novo atendimento de manutenção. A equipe deve estar ATIVA.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Atendimento criado com sucesso",
                content = @Content(schema = @Schema(implementation = AtendimentoResponse.class))),
        @ApiResponse(responseCode = "400", description = "Dados inválidos ou equipe inativa",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Ocorrência ou equipe não encontrada",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class)))
    })
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AtendimentoResponse create(@Valid @RequestBody AtendimentoRequest request) {
        return atendimentoManutencaoService.create(request);
    }

    @Operation(summary = "Listar todos os atendimentos",
            description = "Retorna lista de todos os atendimentos cadastrados")
    @ApiResponse(responseCode = "200", description = "Lista de atendimentos",
            content = @Content(schema = @Schema(implementation = AtendimentoResponse.class)))
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<AtendimentoResponse> findAll() {
        return atendimentoManutencaoService.findAll();
    }

    @Operation(summary = "Buscar atendimento por ID",
            description = "Retorna os dados de um atendimento específico")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Atendimento encontrado",
                content = @Content(schema = @Schema(implementation = AtendimentoResponse.class))),
        @ApiResponse(responseCode = "404", description = "Atendimento não encontrado",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public AtendimentoResponse findById(
            @Parameter(description = "ID do atendimento", example = "1") @PathVariable Integer id) {
        return atendimentoManutencaoService.findById(id);
    }

    @Operation(summary = "Listar atendimentos por ocorrência",
            description = "Retorna o histórico de atendimentos de uma ocorrência específica")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de atendimentos",
                content = @Content(schema = @Schema(implementation = AtendimentoResponse.class))),
        @ApiResponse(responseCode = "404", description = "Ocorrência não encontrada",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class)))
    })
    @GetMapping("/ocorrencia/{idOcorrencia}")
    @ResponseStatus(HttpStatus.OK)
    public List<AtendimentoResponse> findByOcorrencia(
            @Parameter(description = "ID da ocorrência", example = "1") @PathVariable Integer idOcorrencia) {
        return atendimentoManutencaoService.findByOcorrencia(idOcorrencia);
    }

    @Operation(summary = "Listar atendimentos por equipe",
            description = "Retorna o histórico de atendimentos realizados por uma equipe específica")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de atendimentos",
                content = @Content(schema = @Schema(implementation = AtendimentoResponse.class))),
        @ApiResponse(responseCode = "404", description = "Equipe não encontrada",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class)))
    })
    @GetMapping("/equipe/{idEquipe}")
    @ResponseStatus(HttpStatus.OK)
    public List<AtendimentoResponse> findByEquipe(
            @Parameter(description = "ID da equipe", example = "1") @PathVariable Integer idEquipe) {
        return atendimentoManutencaoService.findByEquipe(idEquipe);
    }

    @Operation(summary = "Atualizar atendimento",
            description = "Atualiza os dados de um atendimento. A equipe deve estar ATIVA se for alterada.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Atendimento atualizado com sucesso",
                content = @Content(schema = @Schema(implementation = AtendimentoResponse.class))),
        @ApiResponse(responseCode = "400", description = "Dados inválidos ou equipe inativa",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Atendimento, ocorrência ou equipe não encontrados",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class)))
    })
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public AtendimentoResponse update(
            @Parameter(description = "ID do atendimento", example = "1") @PathVariable Integer id,
            @Valid @RequestBody AtendimentoRequest request) {
        return atendimentoManutencaoService.update(id, request);
    }

    @Operation(summary = "Excluir atendimento",
            description = "Remove um atendimento do sistema")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Atendimento excluído com sucesso"),
        @ApiResponse(responseCode = "404", description = "Atendimento não encontrado",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class)))
    })
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@Parameter(description = "ID do atendimento", example = "1") @PathVariable Integer id) {
        atendimentoManutencaoService.delete(id);
    }
}