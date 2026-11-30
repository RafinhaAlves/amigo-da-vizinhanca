package com.amigodavizinhanca.api.service;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.amigodavizinhanca.api.database.model.CategoriaEntity;
import com.amigodavizinhanca.api.database.repository.iCategoriaRepository;
import com.amigodavizinhanca.api.dto.Categoria.CategoriaRequest;
import com.amigodavizinhanca.api.dto.Categoria.CategoriaResponse;
import com.amigodavizinhanca.api.exception.BusinessException;
import com.amigodavizinhanca.api.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final iCategoriaRepository categoriaRepository;

    @Transactional
    public CategoriaResponse create(CategoriaRequest request) {
        if (categoriaRepository.existsByNome(request.getNome())) {
            throw new BusinessException("Categoria já cadastrada com o nome: " + request.getNome());
        }

        CategoriaEntity entity = CategoriaEntity.builder()
                .nome(request.getNome())
                .descricao(request.getDescricao())
                .build();

        CategoriaEntity saved = categoriaRepository.save(entity);
        return toResponse(saved);
    }

    public CategoriaResponse findById(int id) {
        CategoriaEntity entity = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada com id: " + id));
        return toResponse(entity);
    }

    public CategoriaResponse findByNome(String nome) {
        CategoriaEntity entity = categoriaRepository.findByNome(nome)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada com nome: " + nome));
        return toResponse(entity);
    }

    public List<CategoriaResponse> findAll() {
        return categoriaRepository.findAllByOrderByNomeAsc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public CategoriaResponse update(int id, CategoriaRequest request) {
        CategoriaEntity existing = categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada com id: " + id));

        if (!existing.getNome().equals(request.getNome()) && categoriaRepository.existsByNome(request.getNome())) {
            throw new BusinessException("Categoria já cadastrada com o nome: " + request.getNome());
        }

        existing.setNome(request.getNome());
        existing.setDescricao(request.getDescricao());

        CategoriaEntity saved = categoriaRepository.save(existing);
        return toResponse(saved);
    }

    @Transactional
    public void delete(int id) {
        if (!categoriaRepository.existsById(id)) {
            throw new ResourceNotFoundException("Categoria não encontrada com id: " + id);
        }
        categoriaRepository.deleteById(id);
    }

    private CategoriaResponse toResponse(CategoriaEntity entity) {
        return CategoriaResponse.builder()
                .idCategoria(entity.getIdCategoria())
                .nome(entity.getNome())
                .descricao(entity.getDescricao())
                .build();
    }
}