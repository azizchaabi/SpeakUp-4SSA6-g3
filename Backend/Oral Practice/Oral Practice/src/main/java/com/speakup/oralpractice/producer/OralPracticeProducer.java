package com.speakup.oralpractice.producer;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class OralPracticeProducer {

    private final RabbitTemplate rabbitTemplate;

    public OralPracticeProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void envoyerNotification(String message) {
        rabbitTemplate.convertAndSend("oralPracticeQueue", message);
        System.out.println("Notification envoyée à RabbitMQ : " + message);
    }
}
