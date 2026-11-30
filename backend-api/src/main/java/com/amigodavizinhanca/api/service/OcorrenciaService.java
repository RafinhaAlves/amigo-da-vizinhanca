package com.amigodavizinhanca.api.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.amigodavizinhanca.api.database.model.CategoriaEntity;
import com.amigodavizinhanca.api.database.model.EquipeManutencaoEntity;
import com.amigodavizinhanca.api.database.model.EquipeOcorrenciaEntity;
import com.amigodavizinhanca.api.database.model.MoradorEntity;
import com.amigodavizinhanca.api.database.model.OcorrenciaEntity;
import com.amigodavizinhanca.api.database.model.PrioridadeAtribuicao;
import com.amigodavizinhanca.api.database.model.StatusOcorrencia;
import com.amigodavizinhanca.api.database.repository.iCategoriaRepository;
import com.amigodavizinhanca.api.database.repository.iEquipeManutencaoRepository;
import com.amigodavizinhanca.api.database.repository.iEquipeOcorrenciaRepository;
import com.amigodavizinhanca.api.database.repository.iMoradorRepository;
import com.amigodavizinhanca.api.database.repository.iOcorrenciaRepository;
import com.amigodavizinhanca.api.dto.Ocorrencia.OcorrenciaRequest;
import com.amigodavizinhanca.api.dto.Ocorrencia.OcorrenciaResponse;
import com.amigodavizinhanca.api.dto.Ocorrencia.OcorrenciaUpdateStatusRequest;
import com.amigodavizinhanca.api.dto.Ocorrencia.OcorrenciaFinalizarRequest;
import com.amigodavizinhanca.api.dto.Ocorrencia.OcorrenciaAtribuicaoEquipeRequest;
import com.amigodavizinhanca.api.exception.BusinessException;
import com.amigodavizinhanca.api.exception.ResourceNotFoundException;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OcorrenciaService {

    private final iOcorrenciaRepository ocorrenciaRepository;
    private final iCategoriaRepository categoriaRepository;
    private final iMoradorRepository moradorRepository;
    private final iEquipeManutencaoRepository equipeManutencaoRepository;
    private final iEquipeOcorrenciaRepository equipeOcorrenciaRepository;

    // Create with idMorador from authenticated user
    @Transactional
    public OcorrenciaResponse create(OcorrenciaRequest request, Integer idMorador) {
        // Validate morador exists
        MoradorEntity morador = moradorRepository.findById(idMorador)
                .orElseThrow(() -> new ResourceNotFoundException("Morador não encontrado com id: " + idMorador));

        // Validate categoria exists
        CategoriaEntity categoria = categoriaRepository.findById(request.getIdCategoria())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada com id: " + request.getIdCategoria()));

        OcorrenciaEntity entity = OcorrenciaEntity.builder()
                .titulo(request.getTitulo())
                .descricao(request.getDescricao())
                .enderecoProblema(request.getEnderecoProblema())
                .morador(morador)
                .categoria(categoria)
                .dataRegistro(LocalDateTime.now())
                .status(StatusOcorrencia.PENDENTE)
                .build();

        OcorrenciaEntity saved = ocorrenciaRepository.save(entity);
        return toResponse(saved);
    }

    // List with filters (status, categoria, morador) and pagination
    @Transactional
    public Page<OcorrenciaResponse> findAll(String status, Integer idCategoria, Integer idMorador, Pageable pageable) {
        // Validate status if provided
        if (status != null) {
            try {
                StatusOcorrencia.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new BusinessException("Status inválido: " + status + ". Valores válidos: PENDENTE, EM_ANDAMENTO, CONCLUIDO, CANCELADO");
            }
        }

        // Filters are optional - just pass them to the repository
        // If they don't match any records, an empty page will be returned
        Page<OcorrenciaEntity> page = ocorrenciaRepository.findAllWithFilters(status, idCategoria, idMorador, pageable);
        return page.map(this::toResponse);
    }

    // Get by id with full details
    public OcorrenciaResponse findById(Integer id) {
        OcorrenciaEntity entity = ocorrenciaRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ocorrência não encontrada com id: " + id));
        return toResponse(entity);
    }

    // Update status (trigger logic: if assigning team, auto-set to EM_ANDAMENTO)
    @Transactional
    public OcorrenciaResponse updateStatus(Integer id, String status) {
        OcorrenciaEntity entity = ocorrenciaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ocorrência não encontrada com id: " + id));

        // Validate status
        StatusOcorrencia newStatus;
        try {
            newStatus = StatusOcorrencia.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BusinessException("Status inválido: " + status + ". Valores válidos: PENDENTE, EM_ANDAMENTO, CONCLUIDO, CANCELADO");
        }

        // Business rule: cannot change status if already CONCLUIDO or CANCELADO
        if (entity.getStatus() == StatusOcorrencia.CONCLUIDO || entity.getStatus() == StatusOcorrencia.CANCELADO) {
            throw new BusinessException("Não é possível alterar status de ocorrência já " + entity.getStatus().getDescricao().toLowerCase());
        }

        entity.setStatus(newStatus);
        OcorrenciaEntity saved = ocorrenciaRepository.save(entity);
        return toResponse(saved);
    }

    // Finalize ocorrencia (stored procedure equivalent)
    @Transactional
    public OcorrenciaResponse finalizar(Integer id, OcorrenciaFinalizarRequest request) {
        OcorrenciaEntity entity = ocorrenciaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ocorrência não encontrada com id: " + id));

        // Block if status IN (CONCLUIDO, CANCELADO)
        if (entity.getStatus() == StatusOcorrencia.CONCLUIDO || entity.getStatus() == StatusOcorrencia.CANCELADO) {
            throw new BusinessException("Não é possível finalizar ocorrência já " + entity.getStatus().getDescricao().toLowerCase());
        }

        // Require solucaoDescricao not blank
        if (request.getSolucaoDescricao() == null || request.getSolucaoDescricao().trim().isEmpty()) {
            throw new BusinessException("Descrição da solução é obrigatória para finalizar a ocorrência");
        }

        // Set status = CONCLUIDO, solucaoDescricao, dataConclusao = now()
        entity.setStatus(StatusOcorrencia.CONCLUIDO);
        entity.setSolucaoDescricao(request.getSolucaoDescricao());
        entity.setConclusaoData(LocalDateTime.now());

        OcorrenciaEntity saved = ocorrenciaRepository.save(entity);
        return toResponse(saved);
    }

    // Assign team (creates EquipeOcorrencia, triggers status change)
    @Transactional
    public OcorrenciaResponse atribuirEquipe(Integer idOcorrencia, OcorrenciaAtribuicaoEquipeRequest request) {
        OcorrenciaEntity ocorrencia = ocorrenciaRepository.findById(idOcorrencia)
                .orElseThrow(() -> new ResourceNotFoundException("Ocorrência não encontrada com id: " + idOcorrencia));

        // Validate equipe exists
        EquipeManutencaoEntity equipe = equipeManutencaoRepository.findById(request.getIdEquipe())
                .orElseThrow(() -> new ResourceNotFoundException("Equipe não encontrada com id: " + request.getIdEquipe()));

        // Validate prioridade if provided
        PrioridadeAtribuicao prioridade = PrioridadeAtribuicao.MEDIA; // default
        if (request.getPrioridade() != null && !request.getPrioridade().trim().isEmpty()) {
            try {
                prioridade = PrioridadeAtribuicao.valueOf(request.getPrioridade().toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new BusinessException("Prioridade inválida: " + request.getPrioridade() + ". Valores válidos: BAIXA, MEDIA, ALTA");
            }
        }

        // Validate prazoEstimado if provided
        LocalDateTime dataAtribuicao = LocalDateTime.now();
        if (request.getPrazoEstimado() != null && request.getPrazoEstimado().isBefore(dataAtribuicao.toLocalDate().atStartOfDay())) {
            throw new BusinessException("Prazo estimado não pode ser anterior à data de atribuição");
        }

        // Check if equipe is already assigned to this ocorrencia
        if (equipeOcorrenciaRepository.existsByIdOcorrenciaAndIdEquipe(idOcorrencia, request.getIdEquipe())) {
            throw new BusinessException("Esta equipe já está atribuída a esta ocorrência");
        }

        // Create EquipeOcorrencia
        EquipeOcorrenciaEntity atribuicao = EquipeOcorrenciaEntity.builder()
                .idOcorrencia(idOcorrencia)
                .idEquipe(request.getIdEquipe())
                .ocorrencia(ocorrencia)
                .equipe(equipe)
                .dataAtribuicao(dataAtribuicao)
                .prazoEstimado(request.getPrazoEstimado() != null ? request.getPrazoEstimado().toLocalDate() : dataAtribuicao.toLocalDate().plusDays(7))
                .prioridadeAtribuicao(prioridade)
                .build();

        equipeOcorrenciaRepository.save(atribuicao);

        // Trigger logic: if ocorrencia status == PENDENTE, update to EM_ANDAMENTO
        if (ocorrencia.getStatus() == StatusOcorrencia.PENDENTE) {
            ocorrencia.setStatus(StatusOcorrencia.EM_ANDAMENTO);
            ocorrenciaRepository.save(ocorrencia);
        }

        return toResponse(ocorrencia);
    }

    // Get total ocorrencias por morador (function equivalent)
    public Integer getTotalOcorrenciasPorMorador(Integer idMorador) {
        if (!moradorRepository.existsById(idMorador)) {
            throw new ResourceNotFoundException("Morador não encontrado com id: " + idMorador);
        }
        return ocorrenciaRepository.countByMorador_IdMorador(idMorador);
    }

    private OcorrenciaResponse toResponse(OcorrenciaEntity entity) {
        return OcorrenciaResponse.builder()
                .idOcorrencia(entity.getIdOcorrencia())
                .titulo(entity.getTitulo())
                .descricao(entity.getDescricao())
                .enderecoProblema(entity.getEnderecoProblema())
                .dataRegistro(entity.getDataRegistro())
                .status(entity.getStatus() != null ? entity.getStatus().getDescricao() : null)
                .solucaoDescricao(entity.getSolucaoDescricao())
                .conclusaoData(entity.getConclusaoData())
                .idMorador(entity.getMorador() != null ? entity.getMorador().getIdMorador() : null)
                .nomeMorador(entity.getMorador() != null ? entity.getMorador().getNome() : null)
                .idCategoria(entity.getCategoria() != null ? entity.getCategoria().getIdCategoria() : null)
                .nomeCategoria(entity.getCategoria() != null ? entity.getCategoria().getNome() : null)
                .build();
    }
}