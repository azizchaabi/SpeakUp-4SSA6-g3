package com.speakup.notification.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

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

    // Exchange commun
    @Bean
    public TopicExchange speakupEventsExchange() {
        return new TopicExchange(exchangeName, true, false);
    }

    // Queue existante - AI Speech Analysis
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

    // Nouvelle Queue - Exam Simulation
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

    // Conversion JSON
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}