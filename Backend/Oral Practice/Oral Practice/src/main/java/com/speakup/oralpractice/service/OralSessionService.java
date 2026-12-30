
package com.speakup.oralpractice.service;

import com.speakup.oralpractice.dto.OralSessionHistoryDTO;
import com.speakup.oralpractice.dto.SpeechAnalyzeRequest;
import com.speakup.oralpractice.dto.SpeechAnalyzeResponse;
import com.speakup.oralpractice.entity.OralSession;
import com.speakup.oralpractice.producer.OralPracticeProducer;
import com.speakup.oralpractice.repository.OralSessionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OralSessionService {

    private final OralSessionRepository oralSessionRepository;
    private final OralPracticeProducer oralPracticeProducer;

    public OralSessionService(
            OralSessionRepository oralSessionRepository,
            OralPracticeProducer oralPracticeProducer) {

        this.oralSessionRepository = oralSessionRepository;
        this.oralPracticeProducer = oralPracticeProducer;
    }

    public void saveSession(
            SpeechAnalyzeRequest request,
            SpeechAnalyzeResponse response) {

        OralSession session = new OralSession();

        session.setSessionId(request.getSessionId());
        session.setUserId(request.getUserId());
        session.setLanguage(request.getLanguage());

        session.setPronunciationScore(response.getPronunciationScore());
        session.setFluencyScore(response.getFluencyScore());
        session.setIntonationScore(response.getIntonationScore());
        session.setOverallScore(response.getOverallScore());

        session.setFeedback(response.getFeedback());
        session.setIsSimulated(response.getIsSimulated());
        session.setCompletedAt(LocalDateTime.now());

        OralSession savedSession = oralSessionRepository.save(session);

        // Publication asynchrone dans RabbitMQ
        String message = "Nouvelle séance orale terminée : "
                + savedSession.getSessionId();
        oralPracticeProducer.envoyerNotification(message);
    }

    public List<OralSessionHistoryDTO> getUserHistory(String userId) {

        return oralSessionRepository
                .findByUserIdOrderByCompletedAtDesc(userId)
                .stream()
                .map(session -> new OralSessionHistoryDTO(
                        session.getSessionId(),
                        session.getUserId(),
                        session.getLanguage(),
                        session.getPronunciationScore(),
                        session.getFluencyScore(),
                        session.getIntonationScore(),
                        session.getOverallScore(),
                        session.getFeedback(),
                        session.getIsSimulated(),
                        session.getCompletedAt()
                ))
                .toList();
    }
}
