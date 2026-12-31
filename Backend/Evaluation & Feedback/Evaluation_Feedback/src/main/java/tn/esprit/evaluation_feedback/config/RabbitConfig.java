package tn.esprit.evaluation_feedback.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
    public static final String EXCHANGE = "speakup.events";
    public static final String QUEUE = "evaluation-feedback-queue";
    public static final String ROUTING_KEY = "speech.analysis.completed";

    @Bean
    TopicExchange speakupEventsExchange() { return new TopicExchange(EXCHANGE, true, false); }
    @Bean Queue evaluationQueue() { return new Queue(QUEUE, true); }
    @Bean Binding evaluationBinding(Queue evaluationQueue, TopicExchange speakupEventsExchange) {
        return BindingBuilder.bind(evaluationQueue).to(speakupEventsExchange).with(ROUTING_KEY);
    }
    @Bean
    MessageConverter jsonMessageConverter() { return new JacksonJsonMessageConverter(); }
}
