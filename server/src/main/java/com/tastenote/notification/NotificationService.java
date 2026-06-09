package com.tastenote.notification;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.tastenote.common.PageResponse;
import com.tastenote.interaction.InteractionEventMessage;
import com.tastenote.user.UserMapper;
import com.tastenote.user.UserSummary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {
    private final NotificationMapper notificationMapper;
    private final UserMapper userMapper;

    public NotificationService(NotificationMapper notificationMapper, UserMapper userMapper) {
        this.notificationMapper = notificationMapper;
        this.userMapper = userMapper;
    }

    @Transactional
    public void createFromEvent(InteractionEventMessage message) {
        if (message.receiverId() == null || message.receiverId().equals(message.actorId())) {
            return;
        }
        NotificationEntity notification = new NotificationEntity();
        notification.setReceiverId(message.receiverId());
        notification.setActorId(message.actorId());
        notification.setType(message.eventType());
        notification.setBizId(message.bizId());
        notification.setContent(content(message.eventType()));
        notification.setReadFlag(false);
        notificationMapper.insert(notification);
    }

    public PageResponse<NotificationResponse> page(Long receiverId, int page, int size) {
        LambdaQueryWrapper<NotificationEntity> wrapper = new LambdaQueryWrapper<NotificationEntity>()
                .eq(NotificationEntity::getReceiverId, receiverId);
        long total = notificationMapper.selectCount(wrapper);
        wrapper.orderByDesc(NotificationEntity::getCreatedAt)
                .last("LIMIT " + Math.max(0, page - 1) * size + ", " + size);
        List<NotificationResponse> items = notificationMapper.selectList(wrapper)
                .stream()
                .map(this::toResponse)
                .toList();
        return new PageResponse<>(items, total, page, size);
    }

    public long unreadCount(Long receiverId) {
        return notificationMapper.selectCount(new LambdaQueryWrapper<NotificationEntity>()
                .eq(NotificationEntity::getReceiverId, receiverId)
                .eq(NotificationEntity::getReadFlag, false));
    }

    @Transactional
    public void markAllRead(Long receiverId) {
        notificationMapper.update(null, new LambdaUpdateWrapper<NotificationEntity>()
                .set(NotificationEntity::getReadFlag, true)
                .eq(NotificationEntity::getReceiverId, receiverId)
                .eq(NotificationEntity::getReadFlag, false));
    }

    private NotificationResponse toResponse(NotificationEntity notification) {
        return new NotificationResponse(notification.getId(), notification.getType(), notification.getBizId(),
                notification.getContent(), Boolean.TRUE.equals(notification.getReadFlag()),
                UserSummary.from(userMapper.selectById(notification.getActorId())), notification.getCreatedAt());
    }

    private String content(String type) {
        return switch (type) {
            case "LIKE" -> "点赞了你的笔记";
            case "FAVORITE" -> "收藏了你的笔记";
            case "COMMENT" -> "评论了你的笔记";
            case "REPLY" -> "回复了你的评论";
            case "FOLLOW" -> "关注了你";
            default -> "与你产生了新的互动";
        };
    }
}
