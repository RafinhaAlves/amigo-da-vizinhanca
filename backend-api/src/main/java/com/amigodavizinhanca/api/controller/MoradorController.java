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
import com.amigodavizinhanca.api.dto.Morador.MoradorRequest;
import com.amigodavizinhanca.api.dto.Morador.MoradorResponse;
import com.amigodavizinhanca.api.dto.Morador.AuthResponse;
import com.amigodavizinhanca.api.dto.Morador.MoradorLoginRequest;
import com.amigodavizinhanca.api.service.MoradorService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@Validated
@RequestMapping("/v1/moradores")
@RequiredArgsConstructor
@Tag(name = "Moradores", description = "Gestão de moradores: cadastro, login, perfil")
public class MoradorController {

    private final MoradorService moradorService;

    @Operation(summary = "Cadastrar novo morador", description = "Registra um novo morador no sistema")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Morador cadastrado com sucesso",
                content = @Content(schema = @Schema(implementation = MoradorResponse.class))),
        @ApiResponse(responseCode = "400", description = "Dados inválidos",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Email já cadastrado",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class)))
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MoradorResponse register(@Valid @RequestBody MoradorRequest request) {
        return moradorService.register(request);
    }

    @Operation(summary = "Login do morador", description = "Autentica morador e retorna um token JWT e seus dados")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Login realizado com sucesso",
                content = @Content(schema = @Schema(implementation = AuthResponse.class))),
        @ApiResponse(responseCode = "401", description = "Credenciais inválidas",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class)))
    })
    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    public AuthResponse login(@Valid @RequestBody MoradorLoginRequest request) {
        return moradorService.login(request);
    }

    @Operation(summary = "Buscar morador por ID", description = "Retorna os dados de um morador específico")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Morador encontrado",
                content = @Content(schema = @Schema(implementation = MoradorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Morador não encontrado",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class)))
    })
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public MoradorResponse findById(
            @Parameter(description = "ID do morador", example = "1") @PathVariable int id) {
        return moradorService.findById(id);
    }

    @Operation(summary = "Listar todos os moradores", description = "Retorna lista de todos os moradores cadastrados")
    @ApiResponse(responseCode = "200", description = "Lista de moradores",
            content = @Content(schema = @Schema(implementation = MoradorResponse.class)))
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<MoradorResponse> findAll() {
        return moradorService.findAll();
    }

    @Operation(summary = "Atualizar morador", description = "Atualiza os dados de um morador")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Morador atualizado com sucesso",
                content = @Content(schema = @Schema(implementation = MoradorResponse.class))),
        @ApiResponse(responseCode = "400", description = "Dados inválidos",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class))),
        @ApiResponse(responseCode = "404", description = "Morador não encontrado",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Email já cadastrado",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class)))
    })
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public MoradorResponse update(
            @Parameter(description = "ID do morador", example = "1") @PathVariable int id,
            @Valid @RequestBody MoradorRequest request) {
        return moradorService.update(id, request);
    }

    @Operation(summary = "Excluir morador", description = "Remove um morador do sistema")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Morador excluído com sucesso"),
        @ApiResponse(responseCode = "404", description = "Morador não encontrado",
                content = @Content(schema = @Schema(implementation = com.amigodavizinhanca.api.exception.ErrorResponse.class)))
    })
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@Parameter(description = "ID do morador", example = "1") @PathVariable int id) {
        moradorService.delete(id);
    }
}