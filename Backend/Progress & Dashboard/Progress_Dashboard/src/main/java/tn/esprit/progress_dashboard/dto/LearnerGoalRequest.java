package tn.esprit.progress_dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LearnerGoalRequest {

    @NotBlank(message = "L'identifiant de l'apprenant (learnerId) est obligatoire.")
    @Schema(description = "Identifiant de l'apprenant (référence logique sans @ManyToOne)", example = "learner-01")
    private String learnerId;

    @NotBlank(message = "Le niveau cible (targetLevel) est obligatoire.")
    @Schema(description = "Niveau CECRL cible (B1, B2, C1 ou C2)", example = "C1")
    private String targetLevel;

    @NotNull(message = "Le score cible (targetScore) est obligatoire.")
    @DecimalMin(value = "0.0", message = "Le score cible doit être compris entre 0 et 100.")
    @DecimalMax(value = "100.0", message = "Le score cible doit être compris entre 0 et 100.")
    @Schema(description = "Score cible sur 100", example = "85.0")
    private Double targetScore;

    @Schema(description = "Date limite de l'objectif (ne peut pas être dans le passé, défaut: +30 jours)", example = "2027-02-01")
    private LocalDate deadline;

    @Schema(description = "Statut de l'objectif (IN_PROGRESS, ACHIEVED, EXPIRED)", example = "IN_PROGRESS")
    private String status;
}
