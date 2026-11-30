package com.amigodavizinhanca.api.service;

import java.util.List;
import org.springframework.stereotype.Service;

import com.amigodavizinhanca.api.database.model.CategoriaEntity;
import com.amigodavizinhanca.api.database.model.OcorrenciaEntity;
import com.amigodavizinhanca.api.database.repository.iCategoriaRepository;
import com.amigodavizinhanca.api.database.repository.iOcorrenciaRepository;
import com.amigodavizinhanca.api.dto.Ocorrencia.OcorrenciasProjection;

import jakarta.persistence.EntityNotFoundException;

import com.amigodavizinhanca.api.dto.Ocorrencia.OcorrenciaRequest;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class OcorrenciaService {
    private final iOcorrenciaRepository ocorrenciaRepository;
    private final iCategoriaRepository categoriaRepository;

    public List<OcorrenciasProjection> getAllOcorrencias() {
        return ocorrenciaRepository.getAllOcorrencias();
    }
    public void save(OcorrenciaRequest dto) {
        CategoriaEntity categoria = categoriaRepository.findById(dto.getIdCategoria())
            .orElseThrow(() -> new EntityNotFoundException("Categoria não encontrada: *" +dto.getIdCategoria()));
        ocorrenciaRepository.save(OcorrenciaEntity.builder()
                            .titulo(dto.getTitulo())
                            .categoria(categoria)
                            .descricao(dto.getDescricao())
                            .enderecoProblema(dto.getEnderecoProblema())
                            .build());
    }
}
