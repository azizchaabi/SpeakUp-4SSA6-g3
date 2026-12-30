package tn.esprit.learning_content.messaging;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tn.esprit.learning_content.dto.LearningContentEvent;
import tn.esprit.learning_content.dto.PublishContentResponse;

@Component
public class LearningContentEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(LearningContentEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    @Value("${speakup.rabbitmq.exchange:speakup.events}")
    private String exchangeName;

    @Value("${speakup.rabbitmq.routing-key.course-published:learning.content.course.published}")
    private String coursePublishedRoutingKey;

    @Value("${speakup.rabbitmq.routing-key.exercise-published:learning.content.exercise.published}")
    private String exercisePublishedRoutingKey;

    @Value("${speakup.rabbitmq.routing-key.exam-published:learning.content.exam.published}")
    private String examPublishedRoutingKey;

    public LearningContentEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @CircuitBreaker(name = "rabbitPublisherCB", fallbackMethod = "publishCourseFallback")
    @Retry(name = "rabbitPublisherRetry")
    public PublishContentResponse publishCourseEvent(LearningContentEvent event) {
        return send(coursePublishedRoutingKey, event);
    }

    @CircuitBreaker(name = "rabbitPublisherCB", fallbackMethod = "publishExerciseFallback")
    @Retry(name = "rabbitPublisherRetry")
    public PublishContentResponse publishExerciseEvent(LearningContentEvent event) {
        return send(exercisePublishedRoutingKey, event);
    }

    @CircuitBreaker(name = "rabbitPublisherCB", fallbackMethod = "publishExamFallback")
    @Retry(name = "rabbitPublisherRetry")
    public PublishContentResponse publishExamEvent(LearningContentEvent event) {
        return send(examPublishedRoutingKey, event);
    }

    public PublishContentResponse publishCourseFallback(LearningContentEvent event, Throwable ex) {
        return buildFallbackResponse(coursePublishedRoutingKey, event, ex);
    }

    public PublishContentResponse publishExerciseFallback(LearningContentEvent event, Throwable ex) {
        return buildFallbackResponse(exercisePublishedRoutingKey, event, ex);
    }

    public PublishContentResponse publishExamFallback(LearningContentEvent event, Throwable ex) {
        return buildFallbackResponse(examPublishedRoutingKey, event, ex);
    }

    private PublishContentResponse send(String routingKey, LearningContentEvent event) {
        rabbitTemplate.convertAndSend(exchangeName, routingKey, event);
        log.info(
                "[RabbitMQ] Published eventType={} contentType={} contentId={} to exchange='{}' routingKey='{}'",
                event.getEventType(),
                event.getContentType(),
                event.getContentId(),
                exchangeName,
                routingKey
        );
        return PublishContentResponse.builder()
                .status("EVENT_PUBLISHED")
                .exchange(exchangeName)
                .routingKey(routingKey)
                .publishedToBroker(true)
                .event(event)
                .build();
    }

    private PublishContentResponse buildFallbackResponse(String routingKey, LearningContentEvent event, Throwable ex) {
        boolean circuitOpen = ex instanceof CallNotPermittedException;
        String status = circuitOpen ? "CIRCUIT_OPEN_FALLBACK" : "BROKER_UNAVAILABLE_FALLBACK";
        log.warn(
                "[Resilience4j Fallback] status={} eventType={} exchange='{}' routingKey='{}' reason={}",
                status,
                event.getEventType(),
                exchangeName,
                routingKey,
                ex.getMessage()
        );
        return PublishContentResponse.builder()
                .status(status)
                .exchange(exchangeName)
                .routingKey(routingKey)
                .publishedToBroker(false)
                .event(event)
                .build();
    }
}
