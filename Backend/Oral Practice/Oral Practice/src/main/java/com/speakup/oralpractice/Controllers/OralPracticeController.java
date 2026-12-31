package com.speakup.oralpractice.Controllers;

import com.speakup.oralpractice.client.SpeechAnalysisClient;
import com.speakup.oralpractice.dto.OralSessionHistoryDTO;
import com.speakup.oralpractice.dto.SpeechAnalyzeRequest;
import com.speakup.oralpractice.dto.SpeechAnalyzeResponse;
import com.speakup.oralpractice.service.OralSessionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
public class OralPracticeController {

    private final SpeechAnalysisClient speechAnalysisClient;
    private final OralSessionService oralSessionService;

    public OralPracticeController(
            SpeechAnalysisClient speechAnalysisClient,
            OralSessionService oralSessionService) {

        this.speechAnalysisClient = speechAnalysisClient;
        this.oralSessionService = oralSessionService;
    }

    // AI Speech Analysis
    @Operation(summary = "Analyser un enregistrement avec AI Speech Analysis")
    @ApiResponse(responseCode = "200", description = "Analyse terminée et séance enregistrée")
    @ApiResponse(responseCode = "400", description = "Données invalides", content = @Content)
    @ApiResponse(responseCode = "503", description = "AI Speech Analysis indisponible", content = @Content)
    @PostMapping("/oral/api/recordings/analyze")
    public ResponseEntity<SpeechAnalyzeResponse> submitAndAnalyzeRecording(
            @Valid @RequestBody SpeechAnalyzeRequest request) {

        if (request.getRecordingId() == null ||
                request.getRecordingId().isBlank()) {

            request.setRecordingId("rec-" + UUID.randomUUID());
        }

        if (request.getSessionId() == null ||
                request.getSessionId().isBlank()) {

            request.setSessionId("session-" + UUID.randomUUID());
        }

        SpeechAnalyzeResponse response =
                speechAnalysisClient.analyzeSpeech(request);

        oralSessionService.saveSession(request, response);

        return ResponseEntity.ok(response);
    }

    // Get a user's oral practice history
    @GetMapping("/oral/api/sessions/history/{userId}")
    public ResponseEntity<List<OralSessionHistoryDTO>> getUserHistory(
            @PathVariable String userId) {

        List<OralSessionHistoryDTO> history =
                oralSessionService.getUserHistory(userId);

        return ResponseEntity.ok(history);
    }
}