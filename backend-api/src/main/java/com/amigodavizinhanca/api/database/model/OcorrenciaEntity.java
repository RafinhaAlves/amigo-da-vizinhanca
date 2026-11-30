package com.amigodavizinhanca.api.database.model;


import java.time.LocalDateTime;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "OCORRENCIA", schema = "dbo")
@NoArgsConstructor
@AllArgsConstructor 
@Getter
@Setter
@Builder 
public class OcorrenciaEntity {
    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    @Column(
        name = "id_ocorrencia"
    )
    private int idOcorrencia;
    // Relacionamento com MoradorEntity (N:1)
    @ManyToOne (optional = false)
    @JoinColumn (
        name = "id_morador"
    ) 
        private MoradorEntity morador;
    // Relacionamento com CategoriaEntity (N:1)
    @ManyToOne (optional = false)
    @JoinColumn(
        name = "id_categoria"
    )
        private CategoriaEntity categoria;
    // Relacionamento com AtendimentoManutencaoEntity (0:N)
    @OneToMany (mappedBy = "ocorrencia")
        private Set<AtendimentoManutencaoEntity> atendimentos;
    // Relacionamento com EquipeManutencaoEntity (N:N)
    @OneToMany (mappedBy = "ocorrencia")
    private Set<EquipeOcorrenciaEntity> atribuicoesEquipe;
    @Column (
        nullable = false,
        length = 100
    )
    private String titulo;
    @Column (
        nullable = false,
        columnDefinition = "TEXT"
    )
    private String descricao;
    @Column(
        name = "data_registro", 
        nullable = false,
        columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
    )
    private LocalDateTime dataRegistro;
    @Column (
        name = "endereco_problema",
        nullable = false,
        length = 200
    )
    private String enderecoProblema;
    @Column (
        nullable = false,
        columnDefinition = "VARCHAR(20) DEFAULT 'PENDENTE'"
    )
    private String status;
    @Column (
        name = "solucao_descricao",
        columnDefinition = "TEXT"
    )
    private String solucaoDescricao;
    @Column (
        name = "data_conclusao",
        columnDefinition = "TIMESTAMP"
    )
    private LocalDateTime conclusaoData;
}
