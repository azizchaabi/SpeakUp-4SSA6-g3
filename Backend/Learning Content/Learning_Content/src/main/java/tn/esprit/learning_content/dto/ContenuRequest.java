package tn.esprit.learning_content.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import tn.esprit.learning_content.entity.TypeContenu;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContenuRequest {

    @NotBlank(message = "Le titre du contenu est obligatoire.")
    @Schema(example = "Vidéo d'introduction aux liaisons")
    private String titre;

    @NotNull(message = "Le type de contenu est obligatoire (VIDEO, AUDIO, TEXTE, PDF, EXERCICE, QUIZ, EXAMEN).")
    @Schema(example = "VIDEO")
    private TypeContenu type;

    @Schema(example = "https://cdn.speakup.tn/videos/intro-b2.mp4")
    private String url;

    @Schema(description = "Durée en secondes", example = "180")
    private Integer duree;

    @NotNull(message = "L'ordre du contenu est obligatoire.")
    @Min(value = 1, message = "L'ordre doit être >= 1.")
    @Schema(example = "1")
    private Integer ordre;
}
