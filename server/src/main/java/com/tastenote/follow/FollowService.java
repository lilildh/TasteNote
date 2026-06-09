package com.tastenote.follow;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tastenote.common.BusinessException;
import com.tastenote.common.PageResponse;
import com.tastenote.interaction.InteractionEventMapper;
import com.tastenote.interaction.InteractionEventMessage;
import com.tastenote.interaction.InteractionEventEntity;
import com.tastenote.interaction.InteractionEventPublisher;
import com.tastenote.security.AuthenticatedUser;
import com.tastenote.user.UserEntity;
import com.tastenote.user.UserMapper;
import com.tastenote.user.UserService;
import com.tastenote.user.UserSummary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class FollowService {
    private final FollowMapper followMapper;
    private final UserMapper userMapper;
    private final UserService userService;
    private final InteractionEventMapper eventMapper;
    private final InteractionEventPublisher eventPublisher;

    public FollowService(FollowMapper followMapper,
                         UserMapper userMapper,
                         UserService userService,
                         InteractionEventMapper eventMapper,
                         InteractionEventPublisher eventPublisher) {
        this.followMapper = followMapper;
        this.userMapper = userMapper;
        this.userService = userService;
        this.eventMapper = eventMapper;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public FollowResponse follow(AuthenticatedUser user, Long followeeId) {
        if (user.id().equals(followeeId)) {
            throw BusinessException.badRequest("不能关注自己");
        }
        userService.requireUser(followeeId);
        FollowEntity follow = followMapper.selectOne(new LambdaQueryWrapper<FollowEntity>()
                .eq(FollowEntity::getFollowerId, user.id()).eq(FollowEntity::getFolloweeId, followeeId));
        boolean changed = false;
        if (follow == null) {
            follow = new FollowEntity();
            follow.setFollowerId(user.id());
            follow.setFolloweeId(followeeId);
            follow.setActive(true);
            followMapper.insert(follow);
            changed = true;
        } else if (!Boolean.TRUE.equals(follow.getActive())) {
            follow.setActive(true);
            followMapper.updateById(follow);
            changed = true;
        }
        if (changed) {
            publishFollow(user.id(), followeeId, follow.getId());
        }
        return new FollowResponse(followeeId, true);
    }

    @Transactional
    public FollowResponse unfollow(AuthenticatedUser user, Long followeeId) {
        FollowEntity follow = followMapper.selectOne(new LambdaQueryWrapper<FollowEntity>()
                .eq(FollowEntity::getFollowerId, user.id()).eq(FollowEntity::getFolloweeId, followeeId));
        if (follow != null && Boolean.TRUE.equals(follow.getActive())) {
            follow.setActive(false);
            followMapper.updateById(follow);
        }
        return new FollowResponse(followeeId, false);
    }

    public PageResponse<UserSummary> followers(Long userId, int page, int size) {
        userService.requireUser(userId);
        LambdaQueryWrapper<FollowEntity> countWrapper = new LambdaQueryWrapper<FollowEntity>()
                .eq(FollowEntity::getFolloweeId, userId)
                .eq(FollowEntity::getActive, true);
        long total = followMapper.selectCount(countWrapper);
        LambdaQueryWrapper<FollowEntity> pageWrapper = new LambdaQueryWrapper<FollowEntity>()
                .eq(FollowEntity::getFolloweeId, userId)
                .eq(FollowEntity::getActive, true)
                .orderByDesc(FollowEntity::getCreatedAt)
                .orderByDesc(FollowEntity::getId);
        pageWrapper.last("LIMIT " + offset(page, size) + ", " + size);
        List<FollowEntity> follows = followMapper.selectList(pageWrapper);
        return new PageResponse<>(usersFor(follows, FollowEntity::getFollowerId), total, page, size);
    }

    public PageResponse<UserSummary> following(Long userId, int page, int size) {
        userService.requireUser(userId);
        LambdaQueryWrapper<FollowEntity> countWrapper = new LambdaQueryWrapper<FollowEntity>()
                .eq(FollowEntity::getFollowerId, userId)
                .eq(FollowEntity::getActive, true);
        long total = followMapper.selectCount(countWrapper);
        LambdaQueryWrapper<FollowEntity> pageWrapper = new LambdaQueryWrapper<FollowEntity>()
                .eq(FollowEntity::getFollowerId, userId)
                .eq(FollowEntity::getActive, true)
                .orderByDesc(FollowEntity::getCreatedAt)
                .orderByDesc(FollowEntity::getId);
        pageWrapper.last("LIMIT " + offset(page, size) + ", " + size);
        List<FollowEntity> follows = followMapper.selectList(pageWrapper);
        return new PageResponse<>(usersFor(follows, FollowEntity::getFolloweeId), total, page, size);
    }

    private void publishFollow(Long actorId, Long receiverId, Long bizId) {
        InteractionEventEntity event = new InteractionEventEntity();
        event.setEventType("FOLLOW");
        event.setActorId(actorId);
        event.setReceiverId(receiverId);
        event.setBizId(bizId);
        event.setPayload("{}");
        event.setStatus("PENDING");
        eventMapper.insert(event);
        eventPublisher.publish(new InteractionEventMessage(event.getId(), "FOLLOW", actorId, receiverId, null, bizId));
        event.setStatus("SENT");
        eventMapper.updateById(event);
    }

    private int offset(int page, int size) {
        return Math.max(0, page - 1) * size;
    }

    private List<UserSummary> usersFor(List<FollowEntity> follows, Function<FollowEntity, Long> userIdSelector) {
        if (follows.isEmpty()) {
            return List.of();
        }
        List<Long> userIds = follows.stream().map(userIdSelector).distinct().toList();
        Map<Long, UserEntity> users = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(UserEntity::getId, Function.identity()));
        return follows.stream()
                .sorted(Comparator.comparing(FollowEntity::getCreatedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())).thenComparing(FollowEntity::getId, Comparator.reverseOrder()))
                .map(userIdSelector)
                .map(users::get)
                .filter(user -> user != null)
                .map(UserSummary::from)
                .toList();
    }
}
