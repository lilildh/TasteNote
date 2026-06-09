package com.tastenote.interaction;

import com.tastenote.notification.NotificationService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "tastenote.events.mode", havingValue = "local")
public class LocalInteractionEventPublisher implements InteractionEventPublisher {
    private final NotificationService notificationService;

    public LocalInteractionEventPublisher(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Override
    public void publish(InteractionEventMessage message) {
        notificationService.createFromEvent(message);
    }
}
