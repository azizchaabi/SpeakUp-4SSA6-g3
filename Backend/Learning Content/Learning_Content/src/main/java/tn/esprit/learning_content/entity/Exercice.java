package tn.esprit.learning_content.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "exercices")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Exercice extends Contenu {

    @Column(nullable = false, length = 1000)
    private String question;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_exercice", nullable = false, length = 30)
    private TypeExercice typeExercice;

    @Column(nullable = false)
    private Integer points;

    public boolean verifierReponse(String reponse) {
        return reponse != null && !reponse.isBlank();
    }
}
