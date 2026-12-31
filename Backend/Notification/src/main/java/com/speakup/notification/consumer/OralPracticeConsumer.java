package com.speakup.notification.consumer;

import com.speakup.notification.config.RabbitMQConfig;
import com.speakup.notification.listener.NotificationListener;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class OralPracticeConsumer {

    private final NotificationListener notificationListener;

    public OralPracticeConsumer(NotificationListener notificationListener) {
        this.notificationListener = notificationListener;
    }

    @RabbitListener(queues = RabbitMQConfig.ORAL_PRACTICE_QUEUE)
    public void recevoirNotification(
            @Payload String message,
            @Header(name = "userId", defaultValue = "inconnu") String userId,
            @Header(name = "sessionId", defaultValue = "inconnu") String sessionId) {

        System.out.println("===========================");
        System.out.println(" NOUVELLE NOTIFICATION ");
        System.out.println("===========================");
        System.out.println(message);
        System.out.println("===========================");

        notificationListener.create(Map.of(
                "source", "ORAL-PRACTICE",
                "eventType", "ORAL_SESSION_COMPLETED",
                "userId", userId,
                "sessionId", sessionId,
                "status", "COMPLETED",
                "message", message));
    }
}
