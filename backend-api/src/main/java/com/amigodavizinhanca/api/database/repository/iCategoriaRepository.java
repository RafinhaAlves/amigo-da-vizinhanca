package com.amigodavizinhanca.api.database.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.amigodavizinhanca.api.database.model.CategoriaEntity;

public interface iCategoriaRepository extends JpaRepository<CategoriaEntity, Integer> {
    Optional<CategoriaEntity> findByNome(String nome);

    boolean existsByNome(String nome);

    List<CategoriaEntity> findAllByOrderByNomeAsc();
}
