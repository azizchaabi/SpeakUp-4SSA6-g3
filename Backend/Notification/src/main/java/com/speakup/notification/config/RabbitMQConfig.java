package com.speakup.notification.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Value("${speakup.rabbitmq.exchange:speakup.events}")
    private String exchangeName;

    @Value("${speakup.rabbitmq.queue:speech-analysis-queue}")
    private String queueName;

    @Value("${speakup.rabbitmq.routing-key:speech.analysis.completed}")
    private String routingKey;

    @Bean
    public TopicExchange speakupEventsExchange() {
        return new TopicExchange(exchangeName, true, false);
    }

    @Bean
    public Queue speechAnalysisQueue() {
        return new Queue(queueName, true);
    }

    @Bean
    public Binding speechAnalysisBinding(Queue speechAnalysisQueue, TopicExchange speakupEventsExchange) {
        return BindingBuilder.bind(speechAnalysisQueue)
                .to(speakupEventsExchange)
                .with(routingKey);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
