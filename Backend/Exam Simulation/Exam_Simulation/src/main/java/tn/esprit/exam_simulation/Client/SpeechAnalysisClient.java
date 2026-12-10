package tn.esprit.exam_simulation.Client;

import tn.esprit.exam_simulation.DTO.SpeechAnalyzeRequest;
import tn.esprit.exam_simulation.DTO.SpeechAnalyzeResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "AI-SPEECH-ANALYSIS")
public interface SpeechAnalysisClient {

    @PostMapping(
            value = "/api/speech/analyze",
            consumes = "application/json",
            produces = "application/json"
    )
    SpeechAnalyzeResponse analyzeSpeech(
            @RequestBody SpeechAnalyzeRequest request
    );
}