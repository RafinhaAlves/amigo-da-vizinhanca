package com.amigodavizinhanca.api.utils;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
@NoArgsConstructor 
@AllArgsConstructor
@Getter
@Setter 
public class ChavesCompostas implements Serializable {
    @Column 
    (
        name = "id_ocorrencia",
        nullable = false
    )
    private int idOcorrencia;
    @Column 
    (
        name = "id_equipe",
        nullable = false
    )
    private int idEquipe;

    @Override
    public boolean equals (Object o) {
        if (this == o) return true;
        if (!(o instanceof ChavesCompostas that)) return false;
        return Objects.equals(idOcorrencia, that.idOcorrencia) &&
        Objects.equals(idEquipe, that.idEquipe);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idOcorrencia, idEquipe);
    }
}
