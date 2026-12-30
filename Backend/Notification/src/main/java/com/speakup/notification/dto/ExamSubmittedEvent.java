package com.speakup.notification.dto;

public record ExamSubmittedEvent(
        String eventType,
        String examId,
        String sessionId,
        String userId,
        String status,
        String message,
        String timestamp
) {
}