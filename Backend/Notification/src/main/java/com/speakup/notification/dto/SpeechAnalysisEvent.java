package com.speakup.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SpeechAnalysisEvent {
    private String eventType;
    private String userId;
    private String sessionId;
    private String recordingId;
    private String message;
    private String status;
    private String language;
    private Double overallScore;
    private Double pronunciationScore;
    private Double fluencyScore;
    private Double intonationScore;
    private String feedback;
    private String timestamp;
}
