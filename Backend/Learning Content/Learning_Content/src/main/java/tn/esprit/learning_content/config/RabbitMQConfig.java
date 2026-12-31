package tn.esprit.learning_content.config;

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

    @Value("${speakup.rabbitmq.learning-queue:learning-content-queue}")
    private String learningQueueName;

    @Value("${speakup.rabbitmq.learning-binding-key:learning.content.*.published}")
    private String learningBindingKey;

    @Bean
    public TopicExchange speakupEventsExchange() {
        return new TopicExchange(exchangeName, true, false);
    }

    @Bean
    public Queue learningContentQueue() {
        return new Queue(learningQueueName, true);
    }

    @Bean
    public Binding learningContentBinding(Queue learningContentQueue, TopicExchange speakupEventsExchange) {
        return BindingBuilder.bind(learningContentQueue)
                .to(speakupEventsExchange)
                .with(learningBindingKey);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
