package com.tastenote.notification;

import com.tastenote.common.ApiResponse;
import com.tastenote.common.PageResponse;
import com.tastenote.security.SecurityUtils;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public ApiResponse<PageResponse<NotificationResponse>> page(@RequestParam(defaultValue = "1") @Min(1) int page,
                                                                 @RequestParam(defaultValue = "20") @Min(1) @Max(50) int size) {
        return ApiResponse.ok(notificationService.page(SecurityUtils.currentUser().id(), page, size));
    }

    @GetMapping("/unread-count")
    public ApiResponse<UnreadCountResponse> unreadCount() {
        return ApiResponse.ok(new UnreadCountResponse(notificationService.unreadCount(SecurityUtils.currentUser().id())));
    }

    @PatchMapping("/read-all")
    public ApiResponse<UnreadCountResponse> markAllRead() {
        Long userId = SecurityUtils.currentUser().id();
        notificationService.markAllRead(userId);
        return ApiResponse.ok(new UnreadCountResponse(notificationService.unreadCount(userId)));
    }
}
