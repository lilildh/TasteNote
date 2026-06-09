package com.tastenote.interaction;

public record InteractionEventMessage(
        Long eventId,
        String eventType,
        Long actorId,
        Long receiverId,
        Long noteId,
        Long bizId
) {
}
