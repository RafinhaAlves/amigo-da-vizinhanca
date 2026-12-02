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

import com.amigodavizinhanca.api.dto.EquipeOcorrencia.EquipeOcorrenciaRequest;
import com.amigodavizinhanca.api.dto.EquipeOcorrencia.EquipeOcorrenciaResponse;
import com.amigodavizinhanca.api.service.EquipeOcorrenciaService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@Validated
@RequestMapping("/v1/ocorrencias/{idOcorrencia}/equipes")
@RequiredArgsConstructor
@Tag(name = "Equipes-Ocorrências", description = "Gestão de atribuições de equipes a ocorrências")
public class EquipeOcorrenciaController {

    private final EquipeOcorrenciaService equipeOcorrenciaService;

    @Operation(summary = "Atribuir equipe a ocorrência",
            description = "Atribui uma equipe a uma ocorrência. Se a ocorrência estiver PENDENTE, seu status muda para EM_ANDAMENTO.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Equipe atribuída com sucesso",
                content = @Content(schema = @Schema(implementation = EquipeOcorrenciaResponse.class))),
        @ApiResponse(responseCode = "400", description = "Equipe inativa, já atribuída, prioridade inválida ou prazo no passado",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Ocorrência ou equipe não encontrada",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class)))
    })
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EquipeOcorrenciaResponse atribuir(
            @Parameter(description = "ID da ocorrência", example = "1") @PathVariable Integer idOcorrencia,
            @Valid @RequestBody EquipeOcorrenciaRequest request) {
        request.setIdOcorrencia(idOcorrencia);
        return equipeOcorrenciaService.atribuir(request);
    }

    @Operation(summary = "Listar equipes atribuídas a uma ocorrência",
            description = "Retorna todas as equipes atribuídas a uma ocorrência específica")
    @ApiResponse(responseCode = "200", description = "Lista de atribuições",
            content = @Content(schema = @Schema(implementation = EquipeOcorrenciaResponse.class)))
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<EquipeOcorrenciaResponse> listarPorOcorrencia(
            @Parameter(description = "ID da ocorrência", example = "1") @PathVariable Integer idOcorrencia) {
        return equipeOcorrenciaService.listarPorOcorrencia(idOcorrencia);
    }

    @Operation(summary = "Remover atribuição de equipe",
            description = "Remove a atribuição de uma equipe a uma ocorrência")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Atribuição removida com sucesso"),
        @ApiResponse(responseCode = "404", description = "Atribuição não encontrada",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class)))
    })
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{idEquipe}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removerAtribuicao(
            @Parameter(description = "ID da ocorrência", example = "1") @PathVariable Integer idOcorrencia,
            @Parameter(description = "ID da equipe", example = "1") @PathVariable Integer idEquipe) {
        equipeOcorrenciaService.removerAtribuicao(idOcorrencia, idEquipe);
    }
}