package com.amigodavizinhanca.api.database.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.NativeQuery;

import com.amigodavizinhanca.api.database.model.OcorrenciaEntity;
import com.amigodavizinhanca.api.dto.Ocorrencia.OcorrenciasProjection;
import java.util.List;

public interface iOcorrenciaRepository extends JpaRepository<OcorrenciaEntity, Integer> {
    @NativeQuery (value = """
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
        """)
    List<OcorrenciasProjection> getAllOcorrencias();
}
