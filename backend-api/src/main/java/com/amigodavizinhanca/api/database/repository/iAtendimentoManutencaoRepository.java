package com.amigodavizinhanca.api.database.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.amigodavizinhanca.api.database.model.AtendimentoManutencaoEntity;

public interface iAtendimentoManutencaoRepository extends JpaRepository<AtendimentoManutencaoEntity, Integer> {
}
