package com.amigodavizinhanca.api.database.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.amigodavizinhanca.api.database.model.MoradorEntity;

public interface iMoradorRepository extends JpaRepository<MoradorEntity, Integer> {
    Optional<MoradorEntity> findByEmail(String email);
    Boolean existsByEmail(String email);
}
