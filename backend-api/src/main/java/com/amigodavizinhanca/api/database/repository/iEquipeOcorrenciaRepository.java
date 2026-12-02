package com.amigodavizinhanca.api.database.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.amigodavizinhanca.api.database.model.EquipeOcorrenciaEntity;
import com.amigodavizinhanca.api.utils.ChavesCompostas;

public interface iEquipeOcorrenciaRepository extends JpaRepository<EquipeOcorrenciaEntity, ChavesCompostas> {
    List<EquipeOcorrenciaEntity> findByIdOcorrencia(Integer idOcorrencia);

    List<EquipeOcorrenciaEntity> findByIdEquipe(Integer idEquipe);

    @Modifying
    @Query("DELETE FROM EquipeOcorrenciaEntity e WHERE e.idOcorrencia = :idOcorrencia")
    void deleteByIdOcorrencia(@Param("idOcorrencia") Integer idOcorrencia);

    boolean existsByIdOcorrenciaAndIdEquipe(Integer idOcorrencia, Integer idEquipe);

    @Modifying
    @Query("DELETE FROM EquipeOcorrenciaEntity e WHERE e.idOcorrencia = :idOcorrencia AND e.idEquipe = :idEquipe")
    void deleteByIdOcorrenciaAndIdEquipe(@Param("idOcorrencia") Integer idOcorrencia, @Param("idEquipe") Integer idEquipe);
}