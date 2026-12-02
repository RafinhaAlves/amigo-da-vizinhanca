package com.amigodavizinhanca.api.database.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.amigodavizinhanca.api.utils.ChavesCompostas;
import jakarta.persistence.IdClass;
import jakarta.persistence.Index;
import jakarta.persistence.*;
import lombok.*;

import com.amigodavizinhanca.api.database.converter.PrioridadeAtribuicaoConverter;

@Entity
@Getter
@Table(name = "EQUIPE_OCORRENCIA", schema = "dbo", indexes = {
    @Index(name = "IDX_EquipeOcorrencia_Ocorrencia", columnList = "id_ocorrencia"),
    @Index(name = "IDX_EquipeOcorrencia_Equipe", columnList = "id_equipe")
})
@IdClass(ChavesCompostas.class)
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Builder
public class EquipeOcorrenciaEntity {

    @Id
    @Column(name = "id_ocorrencia", nullable = false)
    private Integer idOcorrencia;

    @Id
    @Column(name = "id_equipe", nullable = false)
    private Integer idEquipe;

    @ManyToOne(optional = false)
    @JoinColumn(
        name = "id_ocorrencia",
        nullable = false,
        insertable = false,
        updatable = false
    )
    private OcorrenciaEntity ocorrencia;

    @ManyToOne(optional = false)
    @JoinColumn(
        name = "id_equipe",
        nullable = false,
        insertable = false,
        updatable = false
    )
    private EquipeManutencaoEntity equipe;

    @Column(
        name = "data_atribuicao",
        nullable = false
    )
    private LocalDateTime dataAtribuicao;

    @Column(name = "prazo_estimado", nullable = false)
    private LocalDate prazoEstimado;

    @Convert(converter = PrioridadeAtribuicaoConverter.class)
    @Column(name = "prioridade_atribuicao", nullable = false, length = 20)
    private PrioridadeAtribuicao prioridadeAtribuicao;
}