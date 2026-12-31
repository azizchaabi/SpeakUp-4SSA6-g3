package com.speakup.oralpractice.producer;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class OralPracticeProducer {

    private final RabbitTemplate rabbitTemplate;

    public OralPracticeProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void envoyerNotification(String message, String userId) {
        // Le texte reste le message ; userId voyage dans un en-tête RabbitMQ
        rabbitTemplate.convertAndSend("oralPracticeQueue", message, msg -> {
            msg.getMessageProperties().setHeader("userId", userId);
            return msg;
        });
        System.out.println("Notification envoyée à RabbitMQ : " + message);
    }
}
