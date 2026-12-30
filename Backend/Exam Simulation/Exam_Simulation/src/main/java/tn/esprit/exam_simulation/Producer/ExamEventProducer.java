package tn.esprit.exam_simulation.Producer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tn.esprit.exam_simulation.DTO.ExamSubmittedEvent;

@Component
public class ExamEventProducer {

    private static final Logger log =
            LoggerFactory.getLogger(ExamEventProducer.class);

    private final RabbitTemplate rabbitTemplate;

    @Value("${speakup.rabbitmq.exchange}")
    private String exchangeName;

    @Value("${speakup.rabbitmq.exam.routing-key}")
    private String routingKey;

    public ExamEventProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishExamSubmitted(ExamSubmittedEvent event) {

        rabbitTemplate.convertAndSend(
                exchangeName,
                routingKey,
                event
        );

        log.info(
                "[RabbitMQ] Exam event sent: examId={}, userId={}, eventType={}",
                event.examId(),
                event.userId(),
                event.eventType()
        );
    }
}