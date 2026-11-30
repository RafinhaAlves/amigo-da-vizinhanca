package com.amigodavizinhanca.api.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.Valid;
import com.amigodavizinhanca.api.dto.Morador.MoradorRequest;
import com.amigodavizinhanca.api.dto.Morador.MoradorResponse;
import com.amigodavizinhanca.api.dto.Morador.MoradorLoginRequest;
import com.amigodavizinhanca.api.service.MoradorService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@Validated
@RequestMapping("/v1/moradores")
@RequiredArgsConstructor
public class MoradorController {

    private final MoradorService moradorService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MoradorResponse register(@Valid @RequestBody MoradorRequest request) {
        return moradorService.register(request);
    }

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    public MoradorResponse login(@Valid @RequestBody MoradorLoginRequest request) {
        return moradorService.login(request);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public MoradorResponse findById(@PathVariable int id) {
        return moradorService.findById(id);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<MoradorResponse> findAll() {
        return moradorService.findAll();
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public MoradorResponse update(@PathVariable int id, @Valid @RequestBody MoradorRequest request) {
        return moradorService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable int id) {
        moradorService.delete(id);
    }
}