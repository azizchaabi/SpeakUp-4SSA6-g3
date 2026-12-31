package tn.esprit.learning_content.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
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

    public PublishContentResponse publishCourseEvent(LearningContentEvent event) {
        return send(coursePublishedRoutingKey, event);
    }

    public PublishContentResponse publishExerciseEvent(LearningContentEvent event) {
        return send(exercisePublishedRoutingKey, event);
    }

    public PublishContentResponse publishExamEvent(LearningContentEvent event) {
        return send(examPublishedRoutingKey, event);
    }

    private PublishContentResponse send(String routingKey, LearningContentEvent event) {
        try {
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
        } catch (AmqpException ex) {
            log.warn(
                    "[RabbitMQ] Failed to publish eventType={} to exchange='{}' routingKey='{}': {}",
                    event.getEventType(),
                    exchangeName,
                    routingKey,
                    ex.getMessage()
            );
            return PublishContentResponse.builder()
                    .status("BROKER_UNAVAILABLE")
                    .exchange(exchangeName)
                    .routingKey(routingKey)
                    .publishedToBroker(false)
                    .event(event)
                    .build();
        }
    }
}
