package tn.esprit.learning_content.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import tn.esprit.learning_content.entity.Langue;
import tn.esprit.learning_content.entity.NiveauCECRL;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CoursRequest {

    @NotBlank(message = "Le titre du cours est obligatoire.")
    @Schema(example = "Expression orale professionnelle en anglais")
    private String titre;

    @Schema(example = "Préparation complète aux entretiens et présentations orales niveau B2.")
    private String description;

    @NotNull(message = "Le niveau CECRL est obligatoire (B1, B2, C1, C2).")
    @Schema(example = "B2")
    private NiveauCECRL niveauCECRL;

    @NotNull(message = "La langue est obligatoire (FR ou EN).")
    @Schema(example = "EN")
    private Langue langue;

    @NotNull(message = "La durée (en minutes) est obligatoire.")
    @Min(value = 1, message = "La durée doit être supérieure à 0.")
    @Schema(description = "Durée totale du cours en minutes", example = "45")
    private Integer duree;

    @Schema(description = "Si true, le cours est publié immédiatement et notifié via RabbitMQ", example = "false")
    private Boolean estPublie = false;

    @Schema(example = "trainer-01")
    private String authorId = "trainer-01";
}
