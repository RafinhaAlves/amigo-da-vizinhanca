package com.amigodavizinhanca.api.controller;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.Valid;
import com.amigodavizinhanca.api.dto.Ocorrencia.OcorrenciaRequest;
import com.amigodavizinhanca.api.dto.Ocorrencia.OcorrenciasProjection;
import com.amigodavizinhanca.api.service.OcorrenciaService;
import lombok.RequiredArgsConstructor;
import java.util.List;
import org.springframework.web.bind.annotation.*;


@RestController
@Validated 
@RequestMapping ("/v1/ocorrencias")
@RequiredArgsConstructor 
public class OcorrenciasController {

    private final OcorrenciaService ocorrenciaService;

    @GetMapping 
    @ResponseStatus(HttpStatus.OK)
    public List<OcorrenciasProjection> getAllOcorrenciaProjections() {
        return ocorrenciaService.getAllOcorrencias();
    }

    @PostMapping 
    @ResponseStatus (HttpStatus.CREATED)
    public void saveOcorrencia(@Valid @RequestBody OcorrenciaRequest ocorrenciaDto) {
        ocorrenciaService.save(ocorrenciaDto);
    }
}
