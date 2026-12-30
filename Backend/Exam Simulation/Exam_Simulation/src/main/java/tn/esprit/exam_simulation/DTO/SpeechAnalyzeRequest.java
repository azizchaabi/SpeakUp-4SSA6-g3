package tn.esprit.exam_simulation.DTO;

public record SpeechAnalyzeRequest(
        String recordingId,
        String sessionId,
        String userId,
        String language,
        String text
) {
}