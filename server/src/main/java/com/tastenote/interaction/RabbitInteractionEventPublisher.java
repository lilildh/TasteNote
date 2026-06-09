package com.tastenote.interaction;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "tastenote.events.mode", havingValue = "rabbit", matchIfMissing = true)
public class RabbitInteractionEventPublisher implements InteractionEventPublisher {
    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKey;

    public RabbitInteractionEventPublisher(RabbitTemplate rabbitTemplate,
                                           @Value("${tastenote.mq.interaction-exchange}") String exchange,
                                           @Value("${tastenote.mq.notification-routing-key}") String routingKey) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKey = routingKey;
    }

    @Override
    public void publish(InteractionEventMessage message) {
        rabbitTemplate.convertAndSend(exchange, routingKey, message);
    }
}
