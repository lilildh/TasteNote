package com.tastenote.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tastenote.common.BusinessException;
import com.tastenote.follow.FollowEntity;
import com.tastenote.follow.FollowMapper;
import com.tastenote.note.NoteEntity;
import com.tastenote.note.NoteMapper;
import com.tastenote.security.AuthenticatedUser;
import com.tastenote.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class UserService {
    private final UserMapper userMapper;
    private final NoteMapper noteMapper;
    private final FollowMapper followMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserService(UserMapper userMapper,
                       NoteMapper noteMapper,
                       FollowMapper followMapper,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userMapper = userMapper;
        this.noteMapper = noteMapper;
        this.followMapper = followMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (findByUsername(request.username()) != null) {
            throw new BusinessException(HttpStatus.CONFLICT, "用户名已存在");
        }
        UserEntity user = new UserEntity();
        user.setUsername(request.username());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setNickname(request.nickname());
        user.setStatus("ACTIVE");
        userMapper.insert(user);
        return tokenResponse(user);
    }

    public AuthResponse login(LoginRequest request) {
        UserEntity user = findByUsername(request.username());
        if (user == null || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw BusinessException.unauthorized("用户名或密码错误");
        }
        return tokenResponse(user);
    }

    public UserEntity requireUser(Long userId) {
        UserEntity user = userMapper.selectById(userId);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }
        return user;
    }

    public UserProfileResponse profile(Long userId, AuthenticatedUser viewer) {
        UserEntity user = requireUser(userId);
        long noteCount = noteMapper.selectCount(new LambdaQueryWrapper<NoteEntity>()
                .eq(NoteEntity::getAuthorId, userId)
                .eq(NoteEntity::getStatus, "PUBLISHED"));
        long followerCount = followMapper.selectCount(new LambdaQueryWrapper<FollowEntity>()
                .eq(FollowEntity::getFolloweeId, userId)
                .eq(FollowEntity::getActive, true));
        long followingCount = followMapper.selectCount(new LambdaQueryWrapper<FollowEntity>()
                .eq(FollowEntity::getFollowerId, userId)
                .eq(FollowEntity::getActive, true));
        boolean followedByMe = viewer != null && followMapper.selectCount(new LambdaQueryWrapper<FollowEntity>()
                .eq(FollowEntity::getFollowerId, viewer.id())
                .eq(FollowEntity::getFolloweeId, userId)
                .eq(FollowEntity::getActive, true)) > 0;
        return new UserProfileResponse(user.getId(), user.getUsername(), user.getNickname(), user.getAvatarUrl(),
                user.getAvatarObjectKey(), user.getBio(), noteCount, followerCount, followingCount, followedByMe);
    }

    @Transactional
    public UserSummary updateProfile(Long userId, UpdateProfileRequest request) {
        UserEntity user = requireUser(userId);
        user.setNickname(request.nickname().trim());
        user.setBio(blankToNull(request.bio()));
        String avatarUrl = blankToNull(request.avatarUrl());
        user.setAvatarUrl(avatarUrl);
        user.setAvatarObjectKey(avatarUrl == null ? null : normalizeAvatarObjectKey(request.avatarObjectKey()));
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
        return UserSummary.from(user);
    }

    public UserEntity findByUsername(String username) {
        return userMapper.selectOne(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getUsername, username));
    }

    private AuthResponse tokenResponse(UserEntity user) {
        return new AuthResponse(jwtService.createToken(user.getId(), user.getUsername()), UserSummary.from(user));
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private String normalizeAvatarObjectKey(String value) {
        String objectKey = blankToNull(value);
        if (objectKey != null && !objectKey.startsWith("avatars/")) {
            throw BusinessException.badRequest("头像 objectKey 必须使用 avatars/ 前缀");
        }
        return objectKey;
    }
}
