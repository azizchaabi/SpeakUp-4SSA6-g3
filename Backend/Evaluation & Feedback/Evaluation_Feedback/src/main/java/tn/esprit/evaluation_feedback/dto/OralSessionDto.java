package tn.esprit.evaluation_feedback.dto;

public record OralSessionDto(String sessionId, String userId, String language,
                             Double overallScore, String feedback) {}
