package com.amigodavizinhanca.api.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.amigodavizinhanca.api.database.model.AtendimentoManutencaoEntity;
import com.amigodavizinhanca.api.database.model.EquipeManutencaoEntity;
import com.amigodavizinhanca.api.database.model.OcorrenciaEntity;
import com.amigodavizinhanca.api.database.repository.iAtendimentoManutencaoRepository;
import com.amigodavizinhanca.api.database.repository.iEquipeManutencaoRepository;
import com.amigodavizinhanca.api.database.repository.iOcorrenciaRepository;
import com.amigodavizinhanca.api.dto.Atendimento.AtendimentoRequest;
import com.amigodavizinhanca.api.dto.Atendimento.AtendimentoResponse;
import com.amigodavizinhanca.api.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AtendimentoManutencaoService {

    private final iAtendimentoManutencaoRepository atendimentoManutencaoRepository;
    private final iOcorrenciaRepository ocorrenciaRepository;
    private final iEquipeManutencaoRepository equipeManutencaoRepository;

    @Transactional
    public AtendimentoResponse create(AtendimentoRequest request) {
        // Validate ocorrencia exists
        OcorrenciaEntity ocorrencia = ocorrenciaRepository.findById(request.getIdOcorrencia())
                .orElseThrow(() -> new ResourceNotFoundException("Ocorrência não encontrada com id: " + request.getIdOcorrencia()));

        // Validate equipe exists
        EquipeManutencaoEntity equipe = equipeManutencaoRepository.findById(request.getIdEquipe())
                .orElseThrow(() -> new ResourceNotFoundException("Equipe não encontrada com id: " + request.getIdEquipe()));

        // Validate equipe is active
        if (equipe.getStatusEquipe() != com.amigodavizinhanca.api.database.model.StatusEquipe.ATIVA) {
            throw new com.amigodavizinhanca.api.exception.BusinessException("Não é possível criar atendimento para equipe inativa");
        }

        AtendimentoManutencaoEntity entity = AtendimentoManutencaoEntity.builder()
                .ocorrencia(ocorrencia)
                .equipe(equipe)
                .dataAtendimento(request.getDataAtendimento() != null ? request.getDataAtendimento() : java.time.LocalDateTime.now())
                .responsavel(request.getResponsavel())
                .tipoAtividade(request.getTipoAtividade())
                .descricaoAtividade(request.getDescricaoAtividade())
                .resultado(request.getResultado())
                .build();

        AtendimentoManutencaoEntity saved = atendimentoManutencaoRepository.save(entity);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<AtendimentoResponse> findAll() {
        return atendimentoManutencaoRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AtendimentoResponse> findByOcorrencia(Integer idOcorrencia) {
        if (!ocorrenciaRepository.existsById(idOcorrencia)) {
            throw new ResourceNotFoundException("Ocorrência não encontrada com id: " + idOcorrencia);
        }
        return atendimentoManutencaoRepository.findByOcorrenciaIdOcorrencia(idOcorrencia).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AtendimentoResponse> findByEquipe(Integer idEquipe) {
        if (!equipeManutencaoRepository.existsById(idEquipe)) {
            throw new ResourceNotFoundException("Equipe não encontrada com id: " + idEquipe);
        }
        return atendimentoManutencaoRepository.findByEquipeIdEquipeManutencao(idEquipe).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AtendimentoResponse findById(Integer id) {
        AtendimentoManutencaoEntity entity = atendimentoManutencaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Atendimento não encontrado com id: " + id));
        return toResponse(entity);
    }

    @Transactional
    public AtendimentoResponse update(Integer id, AtendimentoRequest request) {
        AtendimentoManutencaoEntity entity = atendimentoManutencaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Atendimento não encontrado com id: " + id));

        // Validate ocorrencia exists if changed
        if (entity.getOcorrencia().getIdOcorrencia() != request.getIdOcorrencia()) {
            OcorrenciaEntity ocorrencia = ocorrenciaRepository.findById(request.getIdOcorrencia())
                    .orElseThrow(() -> new ResourceNotFoundException("Ocorrência não encontrada com id: " + request.getIdOcorrencia()));
            entity.setOcorrencia(ocorrencia);
        }

        // Validate equipe exists if changed
        if (entity.getEquipe().getIdEquipeManutencao() != request.getIdEquipe()) {
            EquipeManutencaoEntity equipe = equipeManutencaoRepository.findById(request.getIdEquipe())
                    .orElseThrow(() -> new ResourceNotFoundException("Equipe não encontrada com id: " + request.getIdEquipe()));

            if (equipe.getStatusEquipe() != com.amigodavizinhanca.api.database.model.StatusEquipe.ATIVA) {
                throw new com.amigodavizinhanca.api.exception.BusinessException("Não é possível atribuir atendimento a equipe inativa");
            }
            entity.setEquipe(equipe);
        }

        entity.setDataAtendimento(request.getDataAtendimento());
        entity.setResponsavel(request.getResponsavel());
        entity.setTipoAtividade(request.getTipoAtividade());
        entity.setDescricaoAtividade(request.getDescricaoAtividade());
        entity.setResultado(request.getResultado());

        AtendimentoManutencaoEntity saved = atendimentoManutencaoRepository.save(entity);
        return toResponse(saved);
    }

    @Transactional
    public void delete(Integer id) {
        if (!atendimentoManutencaoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Atendimento não encontrado com id: " + id);
        }
        atendimentoManutencaoRepository.deleteById(id);
    }

    private AtendimentoResponse toResponse(AtendimentoManutencaoEntity entity) {
        return AtendimentoResponse.builder()
                .idAtendimentoManutencao(entity.getIdAtendimentoManutencao())
                .dataAtendimento(entity.getDataAtendimento())
                .responsavel(entity.getResponsavel())
                .tipoAtividade(entity.getTipoAtividade())
                .descricaoAtividade(entity.getDescricaoAtividade())
                .resultado(entity.getResultado())
                .idOcorrencia(entity.getOcorrencia() != null ? entity.getOcorrencia().getIdOcorrencia() : null)
                .tituloOcorrencia(entity.getOcorrencia() != null ? entity.getOcorrencia().getTitulo() : null)
                .idEquipe(entity.getEquipe() != null ? entity.getEquipe().getIdEquipeManutencao() : null)
                .nomeEquipe(entity.getEquipe() != null ? entity.getEquipe().getNomeEquipe() : null)
                .build();
    }
}