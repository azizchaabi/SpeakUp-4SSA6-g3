package tn.esprit.learning_content.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PublishContentRequest {

    @Schema(description = "Identifiant optionnel du contenu (généré automatiquement si absent)", example = "course-b2-001")
    private String contentId;

    @NotBlank(message = "Le titre est obligatoire")
    @Schema(description = "Titre du cours, de l'exercice ou de l'examen", example = "Se présenter lors d'un entretien en anglais")
    private String title;

    @Schema(description = "Courte description pédagogique", example = "Module complet pour préparer une présentation professionnelle orale.")
    private String description;

    @Schema(description = "Langue cible (FR ou EN)", example = "EN")
    private String language = "FR";

    @Schema(description = "Niveau CECRL (B1, B2, C1, C2)", example = "B2")
    private String cecrLevel = "B1";

    @Schema(description = "Identifiant du formateur ayant publié le contenu", example = "trainer-01")
    private String authorId = "trainer-01";
}
