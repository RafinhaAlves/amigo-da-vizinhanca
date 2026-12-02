package com.amigodavizinhanca.api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.Valid;
import com.amigodavizinhanca.api.dto.Ocorrencia.OcorrenciaRequest;
import com.amigodavizinhanca.api.dto.Ocorrencia.OcorrenciaResponse;
import com.amigodavizinhanca.api.dto.Ocorrencia.OcorrenciaUpdateStatusRequest;
import com.amigodavizinhanca.api.dto.Ocorrencia.OcorrenciaFinalizarRequest;
import com.amigodavizinhanca.api.service.OcorrenciaService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;

@RestController
@Validated
@RequestMapping("/v1/ocorrencias")
@RequiredArgsConstructor
@Tag(name = "Ocorrências", description = "Gestão de ocorrências urbanas")
public class OcorrenciasController {

    private final OcorrenciaService ocorrenciaService;

    @Operation(summary = "Listar ocorrências com filtros e paginação",
            description = "Retorna lista paginada de ocorrências com filtros opcionais por status, categoria e morador")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista paginada de ocorrências",
                content = @Content(schema = @Schema(implementation = Page.class))),
        @ApiResponse(responseCode = "400", description = "Parâmetros inválidos",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class)))
    })
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public Page<OcorrenciaResponse> findAll(
            @Parameter(description = "Filtrar por status", example = "PENDENTE",
                    schema = @Schema(allowableValues = {"PENDENTE", "EM_ANDAMENTO", "CONCLUIDO", "CANCELADO"}))
            @RequestParam(required = false) String status,
            @Parameter(description = "Filtrar por ID da categoria", example = "1")
            @RequestParam(required = false) Integer idCategoria,
            @Parameter(description = "Filtrar por ID do morador", example = "1")
            @RequestParam(required = false) Integer idMorador,
            @PageableDefault(size = 20, sort = "dataRegistro", direction = Sort.Direction.DESC) Pageable pageable) {
        return ocorrenciaService.findAll(status, idCategoria, idMorador, pageable);
    }

    @Operation(summary = "Criar nova ocorrência",
            description = "Registra uma nova ocorrência urbana. Requer um token JWT válido.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Ocorrência criada com sucesso",
                content = @Content(schema = @Schema(implementation = OcorrenciaResponse.class))),
        @ApiResponse(responseCode = "400", description = "Dados inválidos",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Morador ou categoria não encontrados",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class)))
    })
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OcorrenciaResponse create(@Valid @RequestBody OcorrenciaRequest request) {
        return ocorrenciaService.create(request, request.getIdMorador());
    }

    @Operation(summary = "Buscar ocorrência por ID", description = "Retorna os dados completos de uma ocorrência")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Ocorrência encontrada",
                content = @Content(schema = @Schema(implementation = OcorrenciaResponse.class))),
        @ApiResponse(responseCode = "404", description = "Ocorrência não encontrada",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public OcorrenciaResponse findById(
            @Parameter(description = "ID da ocorrência", example = "1") @PathVariable Integer id) {
        return ocorrenciaService.findById(id);
    }

    @Operation(summary = "Atualizar status da ocorrência",
            description = "Altera o status da ocorrência. Não é permitido alterar se já CONCLUIDO ou CANCELADO.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Status atualizado com sucesso",
                content = @Content(schema = @Schema(implementation = OcorrenciaResponse.class))),
        @ApiResponse(responseCode = "400", description = "Status inválido ou regra de negócio violada",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Ocorrência não encontrada",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class)))
    })
    @SecurityRequirement(name = "bearerAuth")
    @PatchMapping("/{id}/status")
    @ResponseStatus(HttpStatus.OK)
    public OcorrenciaResponse updateStatus(
            @Parameter(description = "ID da ocorrência", example = "1") @PathVariable Integer id,
            @Valid @RequestBody OcorrenciaUpdateStatusRequest request) {
        return ocorrenciaService.updateStatus(id, request.getStatus());
    }

    @Operation(summary = "Finalizar ocorrência",
            description = "Finaliza a ocorrência definindo status como CONCLUIDO. Requer descrição da solução.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Ocorrência finalizada com sucesso",
                content = @Content(schema = @Schema(implementation = OcorrenciaResponse.class))),
        @ApiResponse(responseCode = "400", description = "Descrição da solução obrigatória ou regra violada",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Ocorrência não encontrada",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class)))
    })
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/{id}/finalizar")
    @ResponseStatus(HttpStatus.OK)
    public OcorrenciaResponse finalizar(
            @Parameter(description = "ID da ocorrência", example = "1") @PathVariable Integer id,
            @Valid @RequestBody OcorrenciaFinalizarRequest request) {
        return ocorrenciaService.finalizar(id, request);
    }

    @Operation(summary = "Total de ocorrências por morador",
            description = "Retorna a contagem total de ocorrências de um morador específico")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Total de ocorrências",
                content = @Content(schema = @Schema(type = "integer", example = "5"))),
        @ApiResponse(responseCode = "404", description = "Morador não encontrado",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class)))
    })
    @GetMapping("/morador/{idMorador}/total")
    @ResponseStatus(HttpStatus.OK)
    public Integer getTotalOcorrenciasPorMorador(
            @Parameter(description = "ID do morador", example = "1") @PathVariable Integer idMorador) {
        return ocorrenciaService.getTotalOcorrenciasPorMorador(idMorador);
    }
}