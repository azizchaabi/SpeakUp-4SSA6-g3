package com.speakup.notification.listener;

import com.speakup.notification.dto.LearningContentEvent;
import com.speakup.notification.dto.SpeechAnalysisEvent;
import com.speakup.notification.dto.ExamSubmittedEvent;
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

    private static final Logger log =
            LoggerFactory.getLogger(NotificationListener.class);

    private final List<Map<String, Object>> notifications =
            new CopyOnWriteArrayList<>();

    // AI Speech Analysis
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

        notification.put("source", "AI-SPEECH-ANALYSIS");
        notification.put("eventType", event.getEventType());
        notification.put("userId", event.getUserId());
        notification.put("sessionId", event.getSessionId());
        notification.put("status", event.getStatus());
        notification.put("message", event.getMessage());
        notification.put("overallScore", event.getOverallScore());
        notification.put("receivedAt", Instant.now().toString());

        store(notification);
    }

    // Exam Simulation
    @RabbitListener(queues = "${speakup.rabbitmq.exam.queue:exam-submitted-queue}")
    public void handleExamSubmitted(ExamSubmittedEvent event) {

        log.info(
                "[RabbitMQ] Exam submitted: examId={} userId={} sessionId={} status={}",
                event.examId(),
                event.userId(),
                event.sessionId(),
                event.status()
        );

        Map<String, Object> notification = new LinkedHashMap<>();

        notification.put("source", "EXAM-SIMULATION");
        notification.put("eventType", event.eventType());
        notification.put("examId", event.examId());
        notification.put("sessionId", event.sessionId());
        notification.put("userId", event.userId());
        notification.put("status", event.status());
        notification.put("message", event.message());
        notification.put("timestamp", event.timestamp());
        notification.put("receivedAt", Instant.now().toString());

        store(notification);

        log.info("[Notification] {}", event.message());
    }

    // Learning Content
    @RabbitListener(queues = "${speakup.rabbitmq.learning-queue:learning-content-queue}")
    public void handleLearningContentPublished(LearningContentEvent event) {

        log.info(
                "[RabbitMQ] Received learning event={} contentType={} contentId={} title='{}' level={} lang={}",
                event.getEventType(),
                event.getContentType(),
                event.getContentId(),
                event.getTitle(),
                event.getCecrLevel(),
                event.getLanguage()
        );

        Map<String, Object> notification = new LinkedHashMap<>();

        notification.put("source", "LEARNING-CONTENT");
        notification.put("eventId", event.getEventId());
        notification.put("eventType", event.getEventType());
        notification.put("contentType", event.getContentType());
        notification.put("contentId", event.getContentId());
        notification.put("title", event.getTitle());
        notification.put("description", event.getDescription());
        notification.put("language", event.getLanguage());
        notification.put("cecrLevel", event.getCecrLevel());
        notification.put("authorId", event.getAuthorId());
        notification.put("message", event.getMessage());
        notification.put("publishedAt", event.getTimestamp());
        notification.put("receivedAt", Instant.now().toString());

        store(notification);
    }

    public List<Map<String, Object>> getNotifications() {
        return Collections.unmodifiableList(notifications);
    }

    // ---- CRUD en memoire ----
    private void store(Map<String, Object> notification) {
        notification.putIfAbsent("id", java.util.UUID.randomUUID().toString());
        notifications.add(notification);
    }

    public java.util.Optional<Map<String, Object>> findById(String id) {
        return notifications.stream()
                .filter(n -> id.equals(String.valueOf(n.get("id"))))
                .findFirst();
    }

    public Map<String, Object> create(Map<String, Object> body) {
        Map<String, Object> notification = new LinkedHashMap<>();
        notification.put("id", java.util.UUID.randomUUID().toString());
        body.forEach((k, v) -> { if (!"id".equals(k)) notification.put(k, v); });
        notification.put("source", body.getOrDefault("source", "MANUAL"));
        notification.put("receivedAt", Instant.now().toString());
        notifications.add(notification);
        return notification;
    }

    public java.util.Optional<Map<String, Object>> update(String id, Map<String, Object> body) {
        return findById(id).map(n -> {
            body.forEach((k, v) -> { if (!"id".equals(k)) n.put(k, v); });
            return n;
        });
    }

    public boolean delete(String id) {
        return notifications.removeIf(n -> id.equals(String.valueOf(n.get("id"))));
    }
}