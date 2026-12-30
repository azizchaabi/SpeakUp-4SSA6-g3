package tn.esprit.evaluation_feedback.messaging;

import tn.esprit.evaluation_feedback.config.RabbitConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EvaluationProducer {

    private final RabbitTemplate rabbitTemplate;

    public void send(String message) {
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, "evaluation.validated", message);
        log.info("Message envoyé à RabbitMQ : {}", message);
    }
}
