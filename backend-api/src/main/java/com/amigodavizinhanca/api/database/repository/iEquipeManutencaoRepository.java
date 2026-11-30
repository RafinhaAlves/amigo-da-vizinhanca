package com.amigodavizinhanca.api.database.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.amigodavizinhanca.api.database.model.EquipeManutencaoEntity;

public interface iEquipeManutencaoRepository extends JpaRepository<EquipeManutencaoEntity, Integer> {
}
