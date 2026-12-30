package tn.esprit.learning_content.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "exercices_oraux")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ExerciceOral extends Exercice {

    @Column(name = "texte_attendu", nullable = false, length = 1000)
    private String texteAttendu;

    @Column(nullable = false)
    private Double tolerance = 0.75;

    @Override
    public boolean verifierReponse(String reponse) {
        if (reponse == null || reponse.isBlank() || texteAttendu == null || texteAttendu.isBlank()) {
            return false;
        }
        double score = calculerSimilarite(reponse, texteAttendu);
        double seuil = tolerance != null ? tolerance : 0.75;
        return score >= seuil;
    }

    public double evaluer(String transcriptionOuAudio) {
        if (transcriptionOuAudio == null || transcriptionOuAudio.isBlank() || texteAttendu == null || texteAttendu.isBlank()) {
            return 0.0;
        }
        return Math.round(calculerSimilarite(transcriptionOuAudio, texteAttendu) * 1000.0) / 10.0;
    }

    private double calculerSimilarite(String reponse, String attendu) {
        String[] motsAttendus = attendu.toLowerCase().trim().split("\\s+");
        String reponseLower = reponse.toLowerCase().trim();
        if (motsAttendus.length == 0) {
            return 0.0;
        }
        int matches = 0;
        for (String mot : motsAttendus) {
            String cleanMot = mot.replaceAll("[^\\p{L}\\p{N}]", "");
            if (!cleanMot.isEmpty() && reponseLower.contains(cleanMot)) {
                matches++;
            }
        }
        return (double) matches / motsAttendus.length;
    }
}
