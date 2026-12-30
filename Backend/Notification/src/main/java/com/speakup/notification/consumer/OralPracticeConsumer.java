package com.speakup.notification.consumer;

import com.speakup.notification.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class OralPracticeConsumer {

    @RabbitListener(queues = RabbitMQConfig.ORAL_PRACTICE_QUEUE)
    public void recevoirNotification(String message) {
        System.out.println("===========================");
        System.out.println(" NOUVELLE NOTIFICATION ");
        System.out.println("===========================");
        System.out.println(message);
        System.out.println("===========================");
    }
}
