package com.tastenote.notification;

import com.tastenote.user.UserSummary;

import java.time.LocalDateTime;

public record NotificationResponse(
        Long id,
        String type,
        Long bizId,
        String content,
        boolean read,
        UserSummary actor,
        LocalDateTime createdAt
) {
}
