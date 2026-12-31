package com.speakup.oralpractice.client;

import com.speakup.oralpractice.dto.SpeechAnalyzeRequest;
import com.speakup.oralpractice.dto.SpeechAnalyzeResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class SpeechAnalysisClient {

    private static final String AI_SPEECH_SERVICE_URL = "http://AI-SPEECH-ANALYSIS/api/speech/analyze";

    private final RestClient restClient;

    public SpeechAnalysisClient(@Qualifier("loadBalancedRestClientBuilder") RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.build();
    }

    /**
     * Synchronously sends spoken text/recording metadata to AI Speech Analysis via Eureka.
     */
    public SpeechAnalyzeResponse analyzeSpeech(SpeechAnalyzeRequest request) {
        return restClient.post()
                .uri(AI_SPEECH_SERVICE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(SpeechAnalyzeResponse.class);
    }
}
