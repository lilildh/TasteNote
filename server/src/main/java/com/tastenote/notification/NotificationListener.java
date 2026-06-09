package com.tastenote.notification;

import com.tastenote.interaction.InteractionEventMessage;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationListener {
    private final NotificationService notificationService;

    public NotificationListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @RabbitListener(queues = "${tastenote.mq.notification-queue}")
    public void onInteraction(InteractionEventMessage message) {
        notificationService.createFromEvent(message);
    }
}
