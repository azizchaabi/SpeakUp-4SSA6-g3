package com.speakup.oralpractice.client;

import com.speakup.oralpractice.dto.SpeechAnalyzeRequest;
import com.speakup.oralpractice.dto.SpeechAnalyzeResponse;
import com.speakup.oralpractice.exception.InvalidRequestException;
import com.speakup.oralpractice.exception.ServiceUnavailableException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;

@Component
public class SpeechAnalysisClient {

    private static final String AI_SPEECH_SERVICE_URL = "http://AI-SPEECH-ANALYSIS/api/speech/analyze";

    private final RestClient restClient;

    public SpeechAnalysisClient(@Qualifier("loadBalancedRestClientBuilder") RestClient.Builder restClientBuilder) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(10));
        this.restClient = restClientBuilder.requestFactory(factory).build();
    }

    /**
     * Synchronously sends spoken text/recording metadata to AI Speech Analysis via Eureka.
     */
    public SpeechAnalyzeResponse analyzeSpeech(SpeechAnalyzeRequest request) {
        try {
            return restClient.post()
                    .uri(AI_SPEECH_SERVICE_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(SpeechAnalyzeResponse.class);
        } catch (HttpClientErrorException ex) {
            // 4xx : la requête est refusée par AI Speech Analysis
            throw new InvalidRequestException(
                    "Requête refusée par AI Speech Analysis (vérifiez la langue et le texte)");
        } catch (RestClientException | IllegalStateException ex) {
            // Service arrêté, délai dépassé ou aucune instance dans Eureka
            throw new ServiceUnavailableException(
                    "AI Speech Analysis est indisponible, veuillez réessayer plus tard");
        }
    }
}
