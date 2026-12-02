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

import com.amigodavizinhanca.api.dto.Equipe.EquipeRequest;
import com.amigodavizinhanca.api.dto.Equipe.EquipeResponse;
import com.amigodavizinhanca.api.service.EquipeManutencaoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@Validated
@RequestMapping("/v1/equipes")
@RequiredArgsConstructor
@Tag(name = "Equipes", description = "Gestão de equipes de manutenção")
public class EquipeManutencaoController {

    private final EquipeManutencaoService equipeManutencaoService;

    @Operation(summary = "Cadastrar nova equipe", description = "Cria uma nova equipe de manutenção")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Equipe criada com sucesso",
                content = @Content(schema = @Schema(implementation = EquipeResponse.class))),
        @ApiResponse(responseCode = "400", description = "Dados inválidos",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Nome e tipo de serviço já existem",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class)))
    })
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EquipeResponse create(@Valid @RequestBody EquipeRequest request) {
        return equipeManutencaoService.create(request);
    }

    @Operation(summary = "Listar todas as equipes", description = "Retorna lista de todas as equipes cadastradas")
    @ApiResponse(responseCode = "200", description = "Lista de equipes",
            content = @Content(schema = @Schema(implementation = EquipeResponse.class)))
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<EquipeResponse> findAll() {
        return equipeManutencaoService.findAll();
    }

    @Operation(summary = "Listar equipes ativas", description = "Retorna apenas equipes com status ATIVA")
    @ApiResponse(responseCode = "200", description = "Lista de equipes ativas",
            content = @Content(schema = @Schema(implementation = EquipeResponse.class)))
    @GetMapping("/ativas")
    @ResponseStatus(HttpStatus.OK)
    public List<EquipeResponse> findAtivas() {
        return equipeManutencaoService.findAtivas();
    }

    @Operation(summary = "Listar equipes por status", description = "Retorna equipes filtradas por status")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de equipes",
                content = @Content(schema = @Schema(implementation = EquipeResponse.class))),
        @ApiResponse(responseCode = "400", description = "Status inválido",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class)))
    })
    @GetMapping("/status/{status}")
    @ResponseStatus(HttpStatus.OK)
    public List<EquipeResponse> findByStatus(
            @Parameter(description = "Status da equipe", example = "ATIVA", schema = @Schema(allowableValues = {"ATIVA", "INATIVA"})) @PathVariable String status) {
        return equipeManutencaoService.findByStatus(
                com.amigodavizinhanca.api.database.model.StatusEquipe.valueOf(status.toUpperCase()));
    }

    @Operation(summary = "Buscar equipe por ID", description = "Retorna os dados de uma equipe específica")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Equipe encontrada",
                content = @Content(schema = @Schema(implementation = EquipeResponse.class))),
        @ApiResponse(responseCode = "404", description = "Equipe não encontrada",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public EquipeResponse findById(
            @Parameter(description = "ID da equipe", example = "1") @PathVariable Integer id) {
        return equipeManutencaoService.findById(id);
    }

    @Operation(summary = "Atualizar equipe", description = "Atualiza os dados de uma equipe")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Equipe atualizada com sucesso",
                content = @Content(schema = @Schema(implementation = EquipeResponse.class))),
        @ApiResponse(responseCode = "400", description = "Dados inválidos",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Equipe não encontrada",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Nome e tipo de serviço já existem",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class)))
    })
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public EquipeResponse update(
            @Parameter(description = "ID da equipe", example = "1") @PathVariable Integer id,
            @Valid @RequestBody EquipeRequest request) {
        return equipeManutencaoService.update(id, request);
    }

    @Operation(summary = "Excluir equipe", description = "Remove uma equipe do sistema. Não permitido se houver atendimentos ou atribuições associados.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Equipe excluída com sucesso"),
        @ApiResponse(responseCode = "400", description = "Equipe possui associações",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Equipe não encontrada",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class)))
    })
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@Parameter(description = "ID da equipe", example = "1") @PathVariable Integer id) {
        equipeManutencaoService.delete(id);
    }

    @Operation(summary = "Ativar equipe", description = "Muda o status da equipe para ATIVA")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Equipe ativada com sucesso",
                content = @Content(schema = @Schema(implementation = EquipeResponse.class))),
        @ApiResponse(responseCode = "404", description = "Equipe não encontrada",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class)))
    })
    @SecurityRequirement(name = "bearerAuth")
    @PatchMapping("/{id}/ativar")
    @ResponseStatus(HttpStatus.OK)
    public EquipeResponse ativar(
            @Parameter(description = "ID da equipe", example = "1") @PathVariable Integer id) {
        return equipeManutencaoService.ativar(id);
    }

    @Operation(summary = "Inativar equipe", description = "Muda o status da equipe para INATIVA")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Equipe inativada com sucesso",
                content = @Content(schema = @Schema(implementation = EquipeResponse.class))),
        @ApiResponse(responseCode = "404", description = "Equipe não encontrada",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class)))
    })
    @SecurityRequirement(name = "bearerAuth")
    @PatchMapping("/{id}/inativar")
    @ResponseStatus(HttpStatus.OK)
    public EquipeResponse inativar(
            @Parameter(description = "ID da equipe", example = "1") @PathVariable Integer id) {
        return equipeManutencaoService.inativar(id);
    }
}