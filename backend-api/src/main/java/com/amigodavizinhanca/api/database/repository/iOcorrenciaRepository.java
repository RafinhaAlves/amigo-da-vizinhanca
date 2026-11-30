package com.amigodavizinhanca.api.database.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.amigodavizinhanca.api.database.model.OcorrenciaEntity;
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

    @Query(value = """
        SELECT o.id_ocorrencia as idOcorrencia, o.id_morador as idMorador, o.id_categoria as idCategoria,
               o.titulo, o.descricao,
               o.data_registro as dataRegistro, o.endereco_problema as enderecoProblema,
               o.status, o.solucao_descricao as solucaoDescricao, o.data_conclusao as conclusaoData
        FROM dbo.ocorrencia o
        LEFT JOIN dbo.morador m ON o.id_morador = m.id_morador
        LEFT JOIN dbo.categoria c ON o.id_categoria = c.id_categoria
        WHERE (:status IS NULL OR o.status = :status)
          AND (:idCategoria IS NULL OR o.id_categoria = :idCategoria)
          AND (:idMorador IS NULL OR o.id_morador = :idMorador)
        ORDER BY o.data_registro DESC
        """,
        countQuery = """
        SELECT COUNT(*)
        FROM dbo.ocorrencia o
        LEFT JOIN dbo.morador m ON o.id_morador = m.id_morador
        LEFT JOIN dbo.categoria c ON o.id_categoria = c.id_categoria
        WHERE (:status IS NULL OR o.status = :status)
          AND (:idCategoria IS NULL OR o.id_categoria = :idCategoria)
          AND (:idMorador IS NULL OR o.id_morador = :idMorador)
        """, nativeQuery = true)
    Page<OcorrenciaEntity> findAllWithFilters(@Param("status") String status, @Param("idCategoria") Integer idCategoria, @Param("idMorador") Integer idMorador, Pageable pageable);

    int countByMorador_IdMorador(Integer idMorador);
}