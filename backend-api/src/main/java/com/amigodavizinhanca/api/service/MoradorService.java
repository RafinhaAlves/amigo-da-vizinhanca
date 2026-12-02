package com.amigodavizinhanca.api.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.amigodavizinhanca.api.database.model.MoradorEntity;
import com.amigodavizinhanca.api.database.repository.iMoradorRepository;
import com.amigodavizinhanca.api.dto.Morador.AuthResponse;
import com.amigodavizinhanca.api.dto.Morador.MoradorRequest;
import com.amigodavizinhanca.api.dto.Morador.MoradorResponse;
import com.amigodavizinhanca.api.dto.Morador.MoradorLoginRequest;
import com.amigodavizinhanca.api.exception.ConflictException;
import com.amigodavizinhanca.api.exception.InvalidCredentialsException;
import com.amigodavizinhanca.api.exception.ResourceNotFoundException;
import com.amigodavizinhanca.api.security.JwtTokenService;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
@RequiredArgsConstructor
public class MoradorService {

    private final iMoradorRepository moradorRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;

    @Transactional
    public MoradorResponse register(MoradorRequest request) {
        if (moradorRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email já cadastrado");
        }

        MoradorEntity entity = MoradorEntity.builder()
                .nome(request.getNome())
                .email(request.getEmail())
                .senha(passwordEncoder.encode(request.getSenha()))
                .telefone(request.getTelefone())
                .cep(request.getCep())
                .municipio(request.getMunicipio())
                .logradouro(request.getLogradouro())
                .rua(request.getRua())
                .numero(request.getNumero())
                .complemento(request.getComplemento())
                .build();

        MoradorEntity saved = moradorRepository.save(entity);
        return toResponse(saved);
    }

    public AuthResponse login(MoradorLoginRequest request) {
        MoradorEntity morador = moradorRepository.findByEmail(request.getEmail())
                .filter(entity -> passwordEncoder.matches(request.getSenha(), entity.getSenha()))
                .orElseThrow(InvalidCredentialsException::new);
        return new AuthResponse(
                "Bearer",
                jwtTokenService.issueToken(morador.getIdMorador()),
                jwtTokenService.getExpirationSeconds(),
                toResponse(morador));
    }

    public MoradorResponse findById(int id) {
        MoradorEntity entity = moradorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Morador não encontrado com id: " + id));
        return toResponse(entity);
    }

    public MoradorResponse findByEmail(String email) {
        MoradorEntity entity = moradorRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Morador não encontrado com email: " + email));
        return toResponse(entity);
    }

    public List<MoradorResponse> findAll() {
        return moradorRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public MoradorResponse update(int id, MoradorRequest request) {
        MoradorEntity existing = moradorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Morador não encontrado com id: " + id));

        if (!existing.getEmail().equals(request.getEmail()) && moradorRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email já cadastrado");
        }

        existing.setNome(request.getNome());
        existing.setEmail(request.getEmail());
        existing.setSenha(passwordEncoder.encode(request.getSenha()));
        existing.setTelefone(request.getTelefone());
        existing.setCep(request.getCep());
        existing.setMunicipio(request.getMunicipio());
        existing.setLogradouro(request.getLogradouro());
        existing.setRua(request.getRua());
        existing.setNumero(request.getNumero());
        existing.setComplemento(request.getComplemento());

        MoradorEntity saved = moradorRepository.save(existing);
        return toResponse(saved);
    }

    @Transactional
    public void delete(int id) {
        if (!moradorRepository.existsById(id)) {
            throw new ResourceNotFoundException("Morador não encontrado com id: " + id);
        }
        moradorRepository.deleteById(id);
    }

    private MoradorResponse toResponse(MoradorEntity entity) {
        return MoradorResponse.builder()
                .idMorador(entity.getIdMorador())
                .nome(entity.getNome())
                .email(entity.getEmail())
                .telefone(entity.getTelefone())
                .cep(entity.getCep())
                .municipio(entity.getMunicipio())
                .logradouro(entity.getLogradouro())
                .rua(entity.getRua())
                .numero(entity.getNumero())
                .complemento(entity.getComplemento())
                .build();
    }
}