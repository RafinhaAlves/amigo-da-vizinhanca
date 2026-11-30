package com.amigodavizinhanca.api.database.model;

import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "CATEGORIA", schema = "dbo")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class CategoriaEntity {
    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    @Column(name = "id_categoria")
    private int idCategoria;

    @Column(
        name = "nome_categoria",
        nullable = false,
        unique = true,
        length = 50
    )
    private String nome;

    @Column(
        name = "descricao",
        nullable = false,
        length = 200
    )
    private String descricao;

    // Relacionamento com OcorrenciaEntity (0:N)
    @OneToMany(mappedBy = "categoria")
    private Set<OcorrenciaEntity> ocorrencias;
}
