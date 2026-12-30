package tn.esprit.evaluation_feedback.dto;

import tn.esprit.evaluation_feedback.entity.CecrlLevel;
import tn.esprit.evaluation_feedback.entity.Language;
import jakarta.validation.constraints.*;

public record EvaluationRequest(
        @NotBlank String recordingId,
        @NotBlank String learnerId,
        @NotNull Language language,
        CecrlLevel targetLevel,
        String transcription,
        @DecimalMin("0") @DecimalMax("100") Double globalScore) {
}
