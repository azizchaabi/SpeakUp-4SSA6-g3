package com.speakup.oralpractice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SpeechAnalyzeRequest {
    private String recordingId;
    private String sessionId;
    private String userId;
    private String language;
    private String text;
}
