package com.speakup.notification.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // Oral Practice
    public static final String ORAL_PRACTICE_QUEUE = "oralPracticeQueue";

    @Value("${speakup.rabbitmq.exchange:speakup.events}")
    private String exchangeName;

    // AI Speech Analysis
    @Value("${speakup.rabbitmq.queue:speech-analysis-queue}")
    private String queueName;

    @Value("${speakup.rabbitmq.routing-key:speech.analysis.completed}")
    private String routingKey;

    // Exam Simulation
    @Value("${speakup.rabbitmq.exam.queue:exam-submitted-queue}")
    private String examQueueName;

    @Value("${speakup.rabbitmq.exam.routing-key:exam.submitted}")
    private String examRoutingKey;

    // Learning Content
    @Value("${speakup.rabbitmq.learning-queue:learning-content-queue}")
    private String learningQueueName;

    @Value("${speakup.rabbitmq.learning-routing-key:learning.content.*.published}")
    private String learningRoutingKey;

    // Exchange commun
    @Bean
    public TopicExchange speakupEventsExchange() {
        return new TopicExchange(exchangeName, true, false);
    }

    // Queue - AI Speech Analysis
    @Bean
    public Queue speechAnalysisQueue() {
        return new Queue(queueName, true);
    }

    @Bean
    public Binding speechAnalysisBinding(
            @Qualifier("speechAnalysisQueue") Queue speechAnalysisQueue,
            TopicExchange speakupEventsExchange) {

        return BindingBuilder.bind(speechAnalysisQueue)
                .to(speakupEventsExchange)
                .with(routingKey);
    }

    // Queue - Exam Simulation
    @Bean
    public Queue examSubmittedQueue() {
        return new Queue(examQueueName, true);
    }

    @Bean
    public Binding examSubmittedBinding(
            @Qualifier("examSubmittedQueue") Queue examSubmittedQueue,
            TopicExchange speakupEventsExchange) {

        return BindingBuilder.bind(examSubmittedQueue)
                .to(speakupEventsExchange)
                .with(examRoutingKey);
    }

    // Queue - Learning Content
    @Bean
    public Queue learningContentQueue() {
        return new Queue(learningQueueName, true);
    }

    @Bean
    public Binding learningContentBinding(
            @Qualifier("learningContentQueue") Queue learningContentQueue,
            TopicExchange speakupEventsExchange) {

        return BindingBuilder.bind(learningContentQueue)
                .to(speakupEventsExchange)
                .with(learningRoutingKey);
    }

    // Queue - Oral Practice
    @Bean
    public Queue oralPracticeQueue() {
        return new Queue(ORAL_PRACTICE_QUEUE, true);
    }

    // Conversion JSON
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}