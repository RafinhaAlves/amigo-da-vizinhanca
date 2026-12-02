package com.amigodavizinhanca.api.database.model;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Set;

import com.amigodavizinhanca.api.database.converter.StatusOcorrenciaConverter;

@Entity
@Table(name = "OCORRENCIA", schema = "dbo", indexes = {
    @Index(name = "IDX_Ocorrencia_ConsultaPublica", columnList = "status, id_categoria, data_registro DESC"),
    @Index(name = "IDX_Ocorrencia_Morador", columnList = "id_morador"),
    @Index(name = "IDX_Ocorrencia_Categoria", columnList = "id_categoria")
})
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class OcorrenciaEntity {
    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    @Column(name = "id_ocorrencia")
    private int idOcorrencia;

    // Relacionamento com MoradorEntity (N:1)
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_morador")
    private MoradorEntity morador;

    // Relacionamento com CategoriaEntity (N:1)
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_categoria")
    private CategoriaEntity categoria;

    // Relacionamento com AtendimentoManutencaoEntity (0:N)
    @OneToMany(mappedBy = "ocorrencia")
    private Set<AtendimentoManutencaoEntity> atendimentos;

    // Relacionamento com EquipeOcorrenciaEntity (N:N via tabela associativa)
    @OneToMany(mappedBy = "ocorrencia")
    private Set<EquipeOcorrenciaEntity> atribuicoesEquipe;

    @Column(nullable = false, length = 100)
    private String titulo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String descricao;

    @Column(name = "data_registro", nullable = false)
    private LocalDateTime dataRegistro;

    @Column(name = "endereco_problema", nullable = false, length = 200)
    private String enderecoProblema;

    @Convert(converter = StatusOcorrenciaConverter.class)
    @Column(nullable = false, columnDefinition = "VARCHAR(20) DEFAULT 'Pendente'")
    private StatusOcorrencia status;

    @Column(name = "solucao_descricao", columnDefinition = "TEXT")
    private String solucaoDescricao;

    @Column(name = "data_conclusao")
    private LocalDateTime conclusaoData;
}