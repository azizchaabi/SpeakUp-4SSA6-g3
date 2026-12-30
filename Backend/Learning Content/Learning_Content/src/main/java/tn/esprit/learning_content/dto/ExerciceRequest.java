package tn.esprit.learning_content.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import tn.esprit.learning_content.entity.TypeExercice;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExerciceRequest {

    @NotBlank(message = "Le titre de l'exercice est obligatoire.")
    @Schema(example = "Exercice oral : Présentation de 30 secondes")
    private String titre;

    @Schema(example = "https://cdn.speakup.tn/exercises/oral-1")
    private String url;

    @Schema(description = "Durée estimée en secondes", example = "120")
    private Integer duree = 120;

    @NotNull(message = "L'ordre est obligatoire.")
    @Min(value = 1, message = "L'ordre doit être >= 1.")
    @Schema(example = "2")
    private Integer ordre;

    @NotBlank(message = "La question est obligatoire.")
    @Schema(example = "Prononcez correctement la phrase suivante en anglais.")
    private String question;

    @NotNull(message = "Le typeExercice est obligatoire (CHOIX_MULTIPLE, VRAI_FAUX, COMPLETER_LE_TEXTE, EXPRESSION_ORALE).")
    @Schema(example = "EXPRESSION_ORALE")
    private TypeExercice typeExercice;

    @NotNull(message = "Le nombre de points est obligatoire.")
    @Min(value = 1, message = "Les points doivent être >= 1.")
    @Schema(example = "20")
    private Integer points;

    @Schema(description = "Options pour un exercice CHOIX_MULTIPLE")
    private List<String> options;

    @Schema(description = "Indice (0-based) de la bonne réponse pour CHOIX_MULTIPLE", example = "0")
    private Integer indiceBonneReponse;

    @Schema(description = "Texte attendu pour un exercice EXPRESSION_ORALE", example = "Good morning, I am glad to join this speaking session.")
    private String texteAttendu;

    @Schema(description = "Seuil de tolérance entre 0.0 et 1.0 pour EXPRESSION_ORALE", example = "0.75")
    private Double tolerance = 0.75;
}
