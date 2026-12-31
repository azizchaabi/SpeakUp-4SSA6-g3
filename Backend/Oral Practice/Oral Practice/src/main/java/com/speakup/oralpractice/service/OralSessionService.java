
package com.speakup.oralpractice.service;

import com.speakup.oralpractice.dto.OralSessionHistoryDTO;
import com.speakup.oralpractice.dto.SpeechAnalyzeRequest;
import com.speakup.oralpractice.dto.SpeechAnalyzeResponse;
import com.speakup.oralpractice.entity.OralSession;
import com.speakup.oralpractice.exception.BusinessConflictException;
import com.speakup.oralpractice.exception.ResourceNotFoundException;
import com.speakup.oralpractice.producer.OralPracticeProducer;
import com.speakup.oralpractice.repository.OralSessionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class OralSessionService {

    private static final Logger log = LoggerFactory.getLogger(OralSessionService.class);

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
        try {
            oralPracticeProducer.envoyerNotification(
                    message, savedSession.getUserId(), savedSession.getSessionId());
        } catch (AmqpException ex) {
            // La séance est déjà enregistrée : une panne de RabbitMQ ne bloque pas l'utilisateur
            log.warn("RabbitMQ indisponible, notification non envoyée : {}", ex.getMessage());
        }
    }

    // CRUD des séances
    public List<OralSession> getAll() {
        return oralSessionRepository.findAll();
    }

    public OralSession getById(String id) {
        return oralSessionRepository.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("Session " + id + " introuvable"));
    }

    public OralSession create(OralSession session) {
        if (session.getSessionId() == null || session.getSessionId().isBlank()) {
            session.setSessionId("session-" + UUID.randomUUID());
        } else if (oralSessionRepository.existsById(session.getSessionId())) {
            throw new BusinessConflictException("La session existe déjà");
        }
        if (session.getCompletedAt() == null) {
            session.setCompletedAt(LocalDateTime.now());
        }
        return oralSessionRepository.save(session);
    }

    public OralSession update(String id, OralSession session) {
        OralSession existing = getById(id);
        existing.setUserId(session.getUserId());
        existing.setLanguage(session.getLanguage());
        existing.setPronunciationScore(session.getPronunciationScore());
        existing.setFluencyScore(session.getFluencyScore());
        existing.setIntonationScore(session.getIntonationScore());
        existing.setOverallScore(session.getOverallScore());
        existing.setFeedback(session.getFeedback());
        existing.setIsSimulated(session.getIsSimulated());
        return oralSessionRepository.save(existing);
    }

    public void delete(String id) {
        oralSessionRepository.delete(getById(id));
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
