package com.amigodavizinhanca.api.database.model;

import java.util.Set;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "MORADOR", schema = "dbo", indexes = {
    @Index(name = "IDX_Morador_Email", columnList = "email", unique = true)
})
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder 
public class MoradorEntity {
    @Id 
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    @Column(
        name = "id_morador"
    )
    private int idMorador;
    @Column (
        nullable = false,
        length = 100
    )
    private String nome;
    @Column (
        nullable = false,
        unique = true,
        length = 100
    )
    private String email;
    @Column (
        nullable = false,
        length = 100
    )
    private String senha;
    @Column (
        nullable = false,
        length = 15
    )
    private String telefone;
    @Column (
        nullable = false,
        length = 9
    )
    private String cep;
    @Column(
        nullable = false, 
        length = 100)
    private String municipio;
    @Column(
        nullable = false, 
        length = 30)
    private String logradouro;
    @Column (
        nullable = false, 
        length = 150)
    private String rua;
    @Column (
        nullable = false, 
        length = 3)
    private String numero;
    @Column (
        length = 100
    )
    private String complemento;
    // Relacionamento com OcorrenciaEntity (0:N)
    @OneToMany (mappedBy = "morador") 
    private Set<OcorrenciaEntity> ocorrencias;
}
