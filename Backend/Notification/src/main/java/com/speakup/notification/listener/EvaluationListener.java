package com.speakup.notification.listener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class EvaluationListener {

    private static final Logger log = LoggerFactory.getLogger(EvaluationListener.class);

    // Le consommateur déclare sa queue et la lie à l'exchange
    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(value = "evaluation-validated-queue", durable = "true"),
            exchange = @Exchange(value = "speakup.events", type = "topic"),
            key = "evaluation.validated"))
    public void onEvaluationValidated(String message) {
        log.info("NOUVELLE NOTIFICATION : {}", message);
    }
}
