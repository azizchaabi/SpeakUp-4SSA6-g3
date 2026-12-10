package tn.esprit.evaluation_feedback.listener;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tn.esprit.evaluation_feedback.config.RabbitConfig;
import tn.esprit.evaluation_feedback.dto.SpeechAnalysisEvent;

@Slf4j
@Component
public class SpeechAnalysisListener {

    @RabbitListener(queues = RabbitConfig.QUEUE)
    public void onSpeechAnalysisCompleted(SpeechAnalysisEvent event) {
        log.info("Analyse reçue : recordingId={}, score={}", event.recordingId(), event.overallScore());
    }
}