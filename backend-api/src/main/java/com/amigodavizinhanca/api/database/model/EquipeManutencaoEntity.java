package com.amigodavizinhanca.api.database.model;

import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "EQUIPE_MANUTENCAO", schema = "dbo", uniqueConstraints = {
    @UniqueConstraint(name = "UK_EQUIPE_NOME_TIPO", columnNames = {"nome_equipe", "tipo_servico"})
})
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class EquipeManutencaoEntity {
    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    @Column(name = "id_equipe")
    private int idEquipeManutencao;

    // Relacionamento com AtendimentoManutencaoEntity (N:1)
    @OneToMany(mappedBy = "equipe")
    private Set<AtendimentoManutencaoEntity> atendimentos;

    // Relacionamento com OcorrenciaEntity (N:N)
    @OneToMany(mappedBy = "equipe")
    private Set<EquipeOcorrenciaEntity> atribuicoesOcorrencias;

    @Column(name = "nome_equipe", nullable = false, length = 100)
    private String nomeEquipe;

    @Column(name = "tipo_servico", nullable = false, length = 100)
    private String tipoServico;

    @Column(name = "telefone_contato", nullable = false, length = 15)
    private String telefoneContato;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_equipe", nullable = false, length = 20, columnDefinition = "VARCHAR(20) DEFAULT 'ATIVA'")
    private StatusEquipe statusEquipe;
}