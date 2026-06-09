package com.tastenote.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
    @Bean
    public DirectExchange interactionExchange(@Value("${tastenote.mq.interaction-exchange}") String exchange) {
        return new DirectExchange(exchange, true, false);
    }

    @Bean
    public Queue notificationQueue(@Value("${tastenote.mq.notification-queue}") String queue) {
        return new Queue(queue, true);
    }

    @Bean
    public Binding notificationBinding(DirectExchange interactionExchange,
                                       Queue notificationQueue,
                                       @Value("${tastenote.mq.notification-routing-key}") String routingKey) {
        return BindingBuilder.bind(notificationQueue).to(interactionExchange).with(routingKey);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
