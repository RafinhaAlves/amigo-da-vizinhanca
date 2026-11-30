package com.amigodavizinhanca.api.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.Valid;
import com.amigodavizinhanca.api.dto.Ocorrencia.OcorrenciaRequest;
import com.amigodavizinhanca.api.dto.Ocorrencia.OcorrenciaResponse;
import com.amigodavizinhanca.api.dto.Ocorrencia.OcorrenciaUpdateStatusRequest;
import com.amigodavizinhanca.api.dto.Ocorrencia.OcorrenciaFinalizarRequest;
import com.amigodavizinhanca.api.dto.Ocorrencia.OcorrenciaAtribuicaoEquipeRequest;
import com.amigodavizinhanca.api.service.OcorrenciaService;
import lombok.RequiredArgsConstructor;
import java.util.List;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;

@RestController
@Validated
@RequestMapping("/v1/ocorrencias")
@RequiredArgsConstructor
public class OcorrenciasController {

    private final OcorrenciaService ocorrenciaService;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public Page<OcorrenciaResponse> findAll(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Integer idCategoria,
            @RequestParam(required = false) Integer idMorador,
            @PageableDefault(size = 20, sort = "dataRegistro") Pageable pageable) {
        return ocorrenciaService.findAll(status, idCategoria, idMorador, pageable);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OcorrenciaResponse create(@Valid @RequestBody OcorrenciaRequest request) {
        // idMorador comes from authenticated user; for now using from request body
        // In production, this would come from security context
        return ocorrenciaService.create(request, request.getIdMorador());
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public OcorrenciaResponse findById(@PathVariable Integer id) {
        return ocorrenciaService.findById(id);
    }

    @PatchMapping("/{id}/status")
    @ResponseStatus(HttpStatus.OK)
    public OcorrenciaResponse updateStatus(@PathVariable Integer id, @Valid @RequestBody OcorrenciaUpdateStatusRequest request) {
        return ocorrenciaService.updateStatus(id, request.getStatus());
    }

    @PostMapping("/{id}/finalizar")
    @ResponseStatus(HttpStatus.OK)
    public OcorrenciaResponse finalizar(@PathVariable Integer id, @Valid @RequestBody OcorrenciaFinalizarRequest request) {
        return ocorrenciaService.finalizar(id, request);
    }

    @PostMapping("/{id}/equipes")
    @ResponseStatus(HttpStatus.OK)
    public OcorrenciaResponse atribuirEquipe(@PathVariable Integer id, @Valid @RequestBody OcorrenciaAtribuicaoEquipeRequest request) {
        return ocorrenciaService.atribuirEquipe(id, request);
    }

    @GetMapping("/morador/{idMorador}/total")
    @ResponseStatus(HttpStatus.OK)
    public Integer getTotalOcorrenciasPorMorador(@PathVariable Integer idMorador) {
        return ocorrenciaService.getTotalOcorrenciasPorMorador(idMorador);
    }
}