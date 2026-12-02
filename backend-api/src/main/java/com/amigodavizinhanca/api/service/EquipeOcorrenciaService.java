package com.amigodavizinhanca.api.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.amigodavizinhanca.api.database.model.EquipeManutencaoEntity;
import com.amigodavizinhanca.api.database.model.EquipeOcorrenciaEntity;
import com.amigodavizinhanca.api.database.model.OcorrenciaEntity;
import com.amigodavizinhanca.api.database.model.PrioridadeAtribuicao;
import com.amigodavizinhanca.api.database.repository.iEquipeManutencaoRepository;
import com.amigodavizinhanca.api.database.repository.iEquipeOcorrenciaRepository;
import com.amigodavizinhanca.api.database.repository.iOcorrenciaRepository;
import com.amigodavizinhanca.api.dto.EquipeOcorrencia.EquipeOcorrenciaRequest;
import com.amigodavizinhanca.api.dto.EquipeOcorrencia.EquipeOcorrenciaResponse;
import com.amigodavizinhanca.api.exception.BusinessException;
import com.amigodavizinhanca.api.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EquipeOcorrenciaService {

    private final iEquipeOcorrenciaRepository equipeOcorrenciaRepository;
    private final iOcorrenciaRepository ocorrenciaRepository;
    private final iEquipeManutencaoRepository equipeManutencaoRepository;

    @Transactional
    public EquipeOcorrenciaResponse atribuir(EquipeOcorrenciaRequest request) {
        // Validate ocorrencia exists
        OcorrenciaEntity ocorrencia = ocorrenciaRepository.findById(request.getIdOcorrencia())
                .orElseThrow(() -> new ResourceNotFoundException("Ocorrência não encontrada com id: " + request.getIdOcorrencia()));

        // Validate equipe exists
        EquipeManutencaoEntity equipe = equipeManutencaoRepository.findById(request.getIdEquipe())
                .orElseThrow(() -> new ResourceNotFoundException("Equipe não encontrada com id: " + request.getIdEquipe()));

        // Validate equipe is active
        if (equipe.getStatusEquipe() != com.amigodavizinhanca.api.database.model.StatusEquipe.ATIVA) {
            throw new BusinessException("Não é possível atribuir uma equipe inativa");
        }

        // Check if already assigned
        if (equipeOcorrenciaRepository.existsByIdOcorrenciaAndIdEquipe(request.getIdOcorrencia(), request.getIdEquipe())) {
            throw new BusinessException("Esta equipe já está atribuída a esta ocorrência");
        }

        // Validate prioridade
        PrioridadeAtribuicao prioridade;
        try {
            prioridade = PrioridadeAtribuicao.valueOf(request.getPrioridadeAtribuicao().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BusinessException("Prioridade inválida: " + request.getPrioridadeAtribuicao() + ". Valores válidos: BAIXA, MEDIA, ALTA");
        }

        // Validate prazoEstimado is not in the past
        if (request.getPrazoEstimado().isBefore(LocalDate.now())) {
            throw new BusinessException("Prazo estimado não pode ser anterior à data atual");
        }

        // Create EquipeOcorrencia
        EquipeOcorrenciaEntity atribuicao = EquipeOcorrenciaEntity.builder()
                .idOcorrencia(request.getIdOcorrencia())
                .idEquipe(request.getIdEquipe())
                .ocorrencia(ocorrencia)
                .equipe(equipe)
                .dataAtribuicao(request.getDataAtribuicao() != null ? request.getDataAtribuicao() : LocalDateTime.now())
                .prazoEstimado(request.getPrazoEstimado())
                .prioridadeAtribuicao(prioridade)
                .build();

        equipeOcorrenciaRepository.save(atribuicao);

        // Trigger logic: if ocorrencia status == PENDENTE, update to EM_ANDAMENTO
        if (ocorrencia.getStatus() == com.amigodavizinhanca.api.database.model.StatusOcorrencia.PENDENTE) {
            ocorrencia.setStatus(com.amigodavizinhanca.api.database.model.StatusOcorrencia.EM_ANDAMENTO);
            ocorrenciaRepository.save(ocorrencia);
        }

        return toResponse(atribuicao);
    }

    @Transactional(readOnly = true)
    public List<EquipeOcorrenciaResponse> listarPorOcorrencia(Integer idOcorrencia) {
        if (!ocorrenciaRepository.existsById(idOcorrencia)) {
            throw new ResourceNotFoundException("Ocorrência não encontrada com id: " + idOcorrencia);
        }
        return equipeOcorrenciaRepository.findByIdOcorrencia(idOcorrencia).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EquipeOcorrenciaResponse> listarPorEquipe(Integer idEquipe) {
        if (!equipeManutencaoRepository.existsById(idEquipe)) {
            throw new ResourceNotFoundException("Equipe não encontrada com id: " + idEquipe);
        }
        return equipeOcorrenciaRepository.findByIdEquipe(idEquipe).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public void removerAtribuicao(Integer idOcorrencia, Integer idEquipe) {
        if (!equipeOcorrenciaRepository.existsByIdOcorrenciaAndIdEquipe(idOcorrencia, idEquipe)) {
            throw new ResourceNotFoundException("Atribuição não encontrada para ocorrência " + idOcorrencia + " e equipe " + idEquipe);
        }
        equipeOcorrenciaRepository.deleteByIdOcorrenciaAndIdEquipe(idOcorrencia, idEquipe);
    }

    private EquipeOcorrenciaResponse toResponse(EquipeOcorrenciaEntity entity) {
        return EquipeOcorrenciaResponse.builder()
                .idOcorrencia(entity.getIdOcorrencia())
                .idEquipe(entity.getIdEquipe())
                .dataAtribuicao(entity.getDataAtribuicao())
                .prazoEstimado(entity.getPrazoEstimado())
                .prioridadeAtribuicao(entity.getPrioridadeAtribuicao())
                .build();
    }
}