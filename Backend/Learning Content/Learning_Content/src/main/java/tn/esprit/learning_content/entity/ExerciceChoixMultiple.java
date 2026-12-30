package tn.esprit.learning_content.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "exercices_choix_multiple")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ExerciceChoixMultiple extends Exercice {

    @ElementCollection
    @CollectionTable(name = "exercice_qcm_options", joinColumns = @JoinColumn(name = "exercice_id"))
    @Column(name = "option_text", nullable = false)
    private List<String> options = new ArrayList<>();

    @Column(name = "indice_bonne_reponse", nullable = false)
    private Integer indiceBonneReponse;

    @Override
    public boolean verifierReponse(String reponse) {
        if (reponse == null || reponse.isBlank() || options == null || indiceBonneReponse == null) {
            return false;
        }
        String trimmed = reponse.trim();
        try {
            int index = Integer.parseInt(trimmed);
            return index == indiceBonneReponse;
        } catch (NumberFormatException ignored) {
            if (indiceBonneReponse >= 0 && indiceBonneReponse < options.size()) {
                return options.get(indiceBonneReponse).equalsIgnoreCase(trimmed);
            }
            return false;
        }
    }
}
