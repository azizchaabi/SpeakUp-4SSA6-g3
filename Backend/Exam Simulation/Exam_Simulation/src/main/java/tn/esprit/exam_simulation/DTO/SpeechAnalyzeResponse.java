package tn.esprit.exam_simulation.DTO;

public record SpeechAnalyzeResponse(
        String transcription,
        Double pronunciationScore,
        Double fluencyScore,
        Double intonationScore,
        Double overallScore,
        String feedback,
        Boolean isSimulated
) {
}