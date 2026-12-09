package com.speakup.notification.listener;

import com.speakup.notification.dto.SpeechAnalysisEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class NotificationListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationListener.class);
    private final List<Map<String, Object>> notifications = new CopyOnWriteArrayList<>();

    @RabbitListener(queues = "${speakup.rabbitmq.queue:speech-analysis-queue}")
    public void handleSpeechAnalysisCompleted(SpeechAnalysisEvent event) {
        log.info(
                "[RabbitMQ] Received event={} userId={} sessionId={} status={} message={}",
                event.getEventType(),
                event.getUserId(),
                event.getSessionId(),
                event.getStatus(),
                event.getMessage()
        );

        Map<String, Object> notification = new LinkedHashMap<>();
        notification.put("eventType", event.getEventType());
        notification.put("userId", event.getUserId());
        notification.put("sessionId", event.getSessionId());
        notification.put("status", event.getStatus());
        notification.put("message", event.getMessage());
        notification.put("overallScore", event.getOverallScore());
        notification.put("receivedAt", Instant.now().toString());
        notifications.add(notification);
    }

    public List<Map<String, Object>> getNotifications() {
        return Collections.unmodifiableList(notifications);
    }
}
