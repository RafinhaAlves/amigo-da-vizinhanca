package com.amigodavizinhanca.api.database.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.amigodavizinhanca.api.database.model.OcorrenciaEntity;
import com.amigodavizinhanca.api.database.model.StatusOcorrencia;
import com.amigodavizinhanca.api.dto.Ocorrencia.OcorrenciasProjection;
import java.util.List;
import java.util.Optional;

public interface iOcorrenciaRepository extends JpaRepository<OcorrenciaEntity, Integer> {
    @Query(value = """
        SELECT o.id_ocorrencia          idOcorrencia,
                o.titulo                titulo,
                c.nome_categoria        nomeCategoria,
                m.nome                  nomeMorador,
                o.descricao             descricao,
                o.data_registro         dataRegistro,
                o.status                status,
                o.endereco_problema     enderecoProblema
        FROM ocorrencia o
        INNER JOIN morador m ON o.id_morador = m.id_morador
        INNER JOIN categoria AS c ON o.id_categoria = c.id_categoria
        """, nativeQuery = true)
List<OcorrenciasProjection> getAllOcorrencias();

    @Query("SELECT o FROM OcorrenciaEntity o LEFT JOIN FETCH o.morador m LEFT JOIN FETCH o.categoria c WHERE o.idOcorrencia = :id")
    Optional<OcorrenciaEntity> findByIdWithDetails(@Param("id") Integer id);

    List<OcorrenciaEntity> findByMorador_IdMorador(Integer idMorador);

    List<OcorrenciaEntity> findByStatus(String status);

    List<OcorrenciaEntity> findByCategoria_IdCategoria(Integer idCategoria);

    @Modifying
    @Query("UPDATE OcorrenciaEntity o SET o.status = :status WHERE o.idOcorrencia = :id")
    void updateStatus(@Param("id") Integer id, @Param("status") String status);

    @Query("""
        SELECT o FROM OcorrenciaEntity o
        WHERE (:status IS NULL OR o.status = :status)
          AND (:idCategoria IS NULL OR o.categoria.idCategoria = :idCategoria)
          AND (:idMorador IS NULL OR o.morador.idMorador = :idMorador)
        """)
    Page<OcorrenciaEntity> findAllWithFilters(
            @Param("status") StatusOcorrencia status,
            @Param("idCategoria") Integer idCategoria,
            @Param("idMorador") Integer idMorador,
            Pageable pageable);

    int countByMorador_IdMorador(Integer idMorador);
}