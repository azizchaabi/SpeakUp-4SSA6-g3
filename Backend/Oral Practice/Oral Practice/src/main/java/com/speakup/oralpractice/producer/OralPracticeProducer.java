package com.speakup.oralpractice.producer;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class OralPracticeProducer {

    private final RabbitTemplate rabbitTemplate;

    public OralPracticeProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void envoyerNotification(String message, String userId, String sessionId) {
        // Le texte reste le message ; userId et sessionId voyagent dans des en-têtes RabbitMQ
        rabbitTemplate.convertAndSend("oralPracticeQueue", message, msg -> {
            msg.getMessageProperties().setHeader("userId", userId);
            msg.getMessageProperties().setHeader("sessionId", sessionId);
            return msg;
        });
        System.out.println("Notification envoyée à RabbitMQ : " + message);
    }
}
