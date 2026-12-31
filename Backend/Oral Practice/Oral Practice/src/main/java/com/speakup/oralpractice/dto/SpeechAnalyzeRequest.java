package com.speakup.oralpractice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SpeechAnalyzeRequest {
    private String recordingId;
    private String sessionId;
    @NotBlank(message = "userId est obligatoire")
    private String userId;
    private String language;
    @NotBlank(message = "Le texte est obligatoire")
    private String text;
}
