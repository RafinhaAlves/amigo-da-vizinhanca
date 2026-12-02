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
import jakarta.validation.Valid;
import com.amigodavizinhanca.api.dto.Categoria.CategoriaRequest;
import com.amigodavizinhanca.api.dto.Categoria.CategoriaResponse;
import com.amigodavizinhanca.api.service.CategoriaService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@Validated
@RequestMapping("/v1/categorias")
@RequiredArgsConstructor
@Tag(name = "Categorias", description = "Gestão de categorias de ocorrências")
public class CategoriaController {

    private final CategoriaService categoriaService;

    @Operation(summary = "Cadastrar nova categoria", description = "Cria uma nova categoria de ocorrência")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Categoria criada com sucesso",
                content = @Content(schema = @Schema(implementation = CategoriaResponse.class))),
        @ApiResponse(responseCode = "400", description = "Dados inválidos",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Nome de categoria já existe",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class)))
    })
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoriaResponse create(@Valid @RequestBody CategoriaRequest request) {
        return categoriaService.create(request);
    }

    @Operation(summary = "Buscar categoria por ID", description = "Retorna os dados de uma categoria específica")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Categoria encontrada",
                content = @Content(schema = @Schema(implementation = CategoriaResponse.class))),
        @ApiResponse(responseCode = "404", description = "Categoria não encontrada",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public CategoriaResponse findById(
            @Parameter(description = "ID da categoria", example = "1") @PathVariable int id) {
        return categoriaService.findById(id);
    }

    @Operation(summary = "Listar todas as categorias", description = "Retorna lista de todas as categorias cadastradas")
    @ApiResponse(responseCode = "200", description = "Lista de categorias",
            content = @Content(schema = @Schema(implementation = CategoriaResponse.class)))
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<CategoriaResponse> findAll() {
        return categoriaService.findAll();
    }

    @Operation(summary = "Atualizar categoria", description = "Atualiza os dados de uma categoria")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Categoria atualizada com sucesso",
                content = @Content(schema = @Schema(implementation = CategoriaResponse.class))),
        @ApiResponse(responseCode = "400", description = "Dados inválidos",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Categoria não encontrada",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Nome de categoria já existe",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class)))
    })
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public CategoriaResponse update(
            @Parameter(description = "ID da categoria", example = "1") @PathVariable int id,
            @Valid @RequestBody CategoriaRequest request) {
        return categoriaService.update(id, request);
    }

    @Operation(summary = "Excluir categoria", description = "Remove uma categoria do sistema")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Categoria excluída com sucesso"),
        @ApiResponse(responseCode = "404", description = "Categoria não encontrada",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class)))
    })
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@Parameter(description = "ID da categoria", example = "1") @PathVariable int id) {
        categoriaService.delete(id);
    }
}