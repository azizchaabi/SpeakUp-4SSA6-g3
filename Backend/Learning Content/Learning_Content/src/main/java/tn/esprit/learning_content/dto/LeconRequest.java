package tn.esprit.learning_content.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LeconRequest {

    @NotBlank(message = "Le titre de la leçon est obligatoire.")
    @Schema(example = "Leçon 1 : Se présenter avec aisance")
    private String titre;

    @NotNull(message = "L'ordre de la leçon est obligatoire.")
    @Min(value = 1, message = "L'ordre doit être >= 1.")
    @Schema(example = "1")
    private Integer ordre;

    @Schema(example = "Vocabulaire clé et structure d'une présentation personnelle.")
    private String description;
}
