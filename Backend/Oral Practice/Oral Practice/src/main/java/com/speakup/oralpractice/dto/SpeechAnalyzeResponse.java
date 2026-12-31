package com.speakup.oralpractice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SpeechAnalyzeResponse {
    private String transcription;
    private Double pronunciationScore;
    private Double fluencyScore;
    private Double intonationScore;
    private Double overallScore;
    private String feedback;
    private Boolean isSimulated;
}
