package com.amigodavizinhanca.api.database.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.amigodavizinhanca.api.database.model.EquipeManutencaoEntity;
import com.amigodavizinhanca.api.database.model.StatusEquipe;

public interface iEquipeManutencaoRepository extends JpaRepository<EquipeManutencaoEntity, Integer> {
    List<EquipeManutencaoEntity> findByStatusEquipe(StatusEquipe status);

    Optional<EquipeManutencaoEntity> findByNomeEquipeAndTipoServico(String nome, String tipo);
}