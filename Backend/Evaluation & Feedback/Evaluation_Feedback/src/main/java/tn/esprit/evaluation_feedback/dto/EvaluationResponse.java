package tn.esprit.evaluation_feedback.dto;

import tn.esprit.evaluation_feedback.entity.*;
import java.time.LocalDateTime;

public record EvaluationResponse(
        Long id, String recordingId, String learnerId, Language language,
        CecrlLevel targetLevel, CecrlLevel estimatedLevel, String transcription,
        Double globalScore, EvaluationStatus status, LocalDateTime createdAt) {

    public static EvaluationResponse from(Evaluation e) {
        return new EvaluationResponse(e.getId(), e.getRecordingId(), e.getLearnerId(), e.getLanguage(),
                e.getTargetLevel(), e.getEstimatedLevel(), e.getTranscription(),
                e.getGlobalScore(), e.getStatus(), e.getCreatedAt());
    }
}
