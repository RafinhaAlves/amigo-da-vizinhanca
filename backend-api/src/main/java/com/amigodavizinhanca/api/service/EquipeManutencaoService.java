package com.amigodavizinhanca.api.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.amigodavizinhanca.api.database.model.EquipeManutencaoEntity;
import com.amigodavizinhanca.api.database.model.StatusEquipe;
import com.amigodavizinhanca.api.database.repository.iEquipeManutencaoRepository;
import com.amigodavizinhanca.api.dto.Equipe.EquipeRequest;
import com.amigodavizinhanca.api.dto.Equipe.EquipeResponse;
import com.amigodavizinhanca.api.exception.BusinessException;
import com.amigodavizinhanca.api.exception.ConflictException;
import com.amigodavizinhanca.api.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EquipeManutencaoService {

    private final iEquipeManutencaoRepository equipeManutencaoRepository;

    @Transactional
    public EquipeResponse create(EquipeRequest request) {
        // Validate unique constraint: nome_equipe + tipo_servico
        Optional<EquipeManutencaoEntity> existing = equipeManutencaoRepository
                .findByNomeEquipeAndTipoServico(request.getNomeEquipe(), request.getTipoServico());
        if (existing.isPresent()) {
            throw new ConflictException("Já existe uma equipe com este nome e tipo de serviço");
        }

        EquipeManutencaoEntity entity = EquipeManutencaoEntity.builder()
                .nomeEquipe(request.getNomeEquipe())
                .tipoServico(request.getTipoServico())
                .telefoneContato(request.getTelefoneContato())
                .statusEquipe(StatusEquipe.ATIVA)
                .build();

        EquipeManutencaoEntity saved = equipeManutencaoRepository.save(entity);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<EquipeResponse> findAll() {
        return equipeManutencaoRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EquipeResponse> findByStatus(StatusEquipe status) {
        return equipeManutencaoRepository.findByStatusEquipe(status).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EquipeResponse> findAtivas() {
        return findByStatus(StatusEquipe.ATIVA);
    }

    @Transactional(readOnly = true)
    public EquipeResponse findById(Integer id) {
        EquipeManutencaoEntity entity = equipeManutencaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipe não encontrada com id: " + id));
        return toResponse(entity);
    }

    @Transactional
    public EquipeResponse update(Integer id, EquipeRequest request) {
        EquipeManutencaoEntity entity = equipeManutencaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipe não encontrada com id: " + id));

        // Validate unique constraint if name or tipo_servico changed
        if (!entity.getNomeEquipe().equals(request.getNomeEquipe())
                || !entity.getTipoServico().equals(request.getTipoServico())) {
            Optional<EquipeManutencaoEntity> existing = equipeManutencaoRepository
                    .findByNomeEquipeAndTipoServico(request.getNomeEquipe(), request.getTipoServico());
            if (existing.isPresent() && existing.get().getIdEquipeManutencao() != id) {
                throw new ConflictException("Já existe uma equipe com este nome e tipo de serviço");
            }
        }

        entity.setNomeEquipe(request.getNomeEquipe());
        entity.setTipoServico(request.getTipoServico());
        entity.setTelefoneContato(request.getTelefoneContato());

        EquipeManutencaoEntity saved = equipeManutencaoRepository.save(entity);
        return toResponse(saved);
    }

    @Transactional
    public void delete(Integer id) {
        EquipeManutencaoEntity entity = equipeManutencaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipe não encontrada com id: " + id));

        // Business rule: cannot delete if has related atendimentos or atribuicoes
        if (!entity.getAtendimentos().isEmpty()) {
            throw new BusinessException("Não é possível excluir equipe que possui atendimentos associados");
        }
        if (!entity.getAtribuicoesOcorrencias().isEmpty()) {
            throw new BusinessException("Não é possível excluir equipe que possui atribuições de ocorrências associadas");
        }

        equipeManutencaoRepository.delete(entity);
    }

    @Transactional
    public EquipeResponse ativar(Integer id) {
        EquipeManutencaoEntity entity = equipeManutencaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipe não encontrada com id: " + id));

        entity.setStatusEquipe(StatusEquipe.ATIVA);
        EquipeManutencaoEntity saved = equipeManutencaoRepository.save(entity);
        return toResponse(saved);
    }

    @Transactional
    public EquipeResponse inativar(Integer id) {
        EquipeManutencaoEntity entity = equipeManutencaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipe não encontrada com id: " + id));

        entity.setStatusEquipe(StatusEquipe.INATIVA);
        EquipeManutencaoEntity saved = equipeManutencaoRepository.save(entity);
        return toResponse(saved);
    }

    private EquipeResponse toResponse(EquipeManutencaoEntity entity) {
        return EquipeResponse.builder()
                .idEquipeManutencao(entity.getIdEquipeManutencao())
                .nomeEquipe(entity.getNomeEquipe())
                .tipoServico(entity.getTipoServico())
                .telefoneContato(entity.getTelefoneContato())
                .statusEquipe(entity.getStatusEquipe())
                .build();
    }
}