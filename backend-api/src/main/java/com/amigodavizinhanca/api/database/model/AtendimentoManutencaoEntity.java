package com.amigodavizinhanca.api.database.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "ATENDIMENTO", schema = "dbo", indexes = {
    @Index(name = "IDX_Atendimento_Ocorrencia", columnList = "id_ocorrencia"),
    @Index(name = "IDX_Atendimento_Equipe", columnList = "id_equipe")
})
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder 
public class AtendimentoManutencaoEntity {
    @Id 
    @GeneratedValue (strategy = jakarta.persistence.GenerationType.IDENTITY)
    @Column (
        name = "id_atendimento"
    )
    private int idAtendimentoManutencao;
    @Column (
        name = "data_atendimento", 
        nullable = false
    )
    private LocalDateTime dataAtendimento;
    @Column (
        nullable = false
    )
    private String responsavel;
    @Column (
        name = "tipo_atividade",
        nullable = false
    )
    private String tipoAtividade;
    @Column (
        name = "descricao_atividade",
        nullable = false, 
        length = 200
    )
    private String descricaoAtividade;
    @Column (
        nullable = false,
        length = 200
    )
    private String resultado;
    // Relacionamento com EquipeManutencaoEntity (0:N)
    @ManyToOne(optional = false)
    @JoinColumn(
        name = "id_equipe", 
        nullable = false
    )
    private EquipeManutencaoEntity equipe;
    // Relacionamento com OcorrenciaEntity (N:1)
    @ManyToOne (optional = false)
    @JoinColumn (
        name = "id_ocorrencia"
    ) 
        private OcorrenciaEntity ocorrencia;
}
