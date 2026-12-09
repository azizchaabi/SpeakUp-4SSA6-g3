package com.speakup.oralpractice.Controllers;

import com.speakup.oralpractice.client.SpeechAnalysisClient;
import com.speakup.oralpractice.dto.SpeechAnalyzeRequest;
import com.speakup.oralpractice.dto.SpeechAnalyzeResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/oral/api/recordings")
public class OralPracticeController {

    private final SpeechAnalysisClient speechAnalysisClient;

    public OralPracticeController(SpeechAnalysisClient speechAnalysisClient) {
        this.speechAnalysisClient = speechAnalysisClient;
    }

    /**
     * Receives an oral practice recording submission and synchronously calls
     * AI Speech Analysis to obtain pronunciation, fluency, intonation scores and feedback.
     */
    @PostMapping("/analyze")
    public ResponseEntity<SpeechAnalyzeResponse> submitAndAnalyzeRecording(
            @RequestBody SpeechAnalyzeRequest request) {
        if (request.getRecordingId() == null || request.getRecordingId().isBlank()) {
            request.setRecordingId("rec-" + UUID.randomUUID());
        }
        SpeechAnalyzeResponse response = speechAnalysisClient.analyzeSpeech(request);
        return ResponseEntity.ok(response);
    }
}
