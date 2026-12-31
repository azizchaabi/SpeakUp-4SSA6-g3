package tn.esprit.evaluation_feedback.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SpeechAnalysisEvent(
        String eventType, String userId, String sessionId, String recordingId,
        String status, String language, Double overallScore,
        Double pronunciationScore, Double fluencyScore, Double intonationScore,
        String feedback, String timestamp) {}