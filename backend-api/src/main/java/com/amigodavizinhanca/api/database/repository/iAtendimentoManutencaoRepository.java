package com.amigodavizinhanca.api.database.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.amigodavizinhanca.api.database.model.AtendimentoManutencaoEntity;

import java.util.List;

public interface iAtendimentoManutencaoRepository extends JpaRepository<AtendimentoManutencaoEntity, Integer> {
    List<AtendimentoManutencaoEntity> findByOcorrenciaIdOcorrencia(Integer idOcorrencia);
    List<AtendimentoManutencaoEntity> findByEquipeIdEquipeManutencao(Integer idEquipe);
}
