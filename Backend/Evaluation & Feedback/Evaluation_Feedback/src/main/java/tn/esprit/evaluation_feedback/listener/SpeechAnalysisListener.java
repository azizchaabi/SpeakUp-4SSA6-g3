package tn.esprit.evaluation_feedback.listener;

import tn.esprit.evaluation_feedback.config.RabbitConfig;
import tn.esprit.evaluation_feedback.dto.SpeechAnalysisEvent;
import tn.esprit.evaluation_feedback.service.EvaluationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SpeechAnalysisListener {

    private final EvaluationService service;

    @RabbitListener(queues = RabbitConfig.QUEUE)
    public void onSpeechAnalysisCompleted(SpeechAnalysisEvent event) {
        if (event.recordingId() == null || event.userId() == null || event.language() == null) {
            log.warn("Message ignoré : recordingId, userId ou language manquant");
            return;
        }
        service.createFromAnalysis(event);
        log.info("Analyse traitée : recordingId={}", event.recordingId());
    }
}
