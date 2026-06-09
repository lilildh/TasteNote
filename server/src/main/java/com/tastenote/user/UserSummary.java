package com.tastenote.user;

public record UserSummary(Long id, String username, String nickname, String avatarUrl, String avatarObjectKey, String bio) {
    public static UserSummary from(UserEntity user) {
        return new UserSummary(user.getId(), user.getUsername(), user.getNickname(),
                user.getAvatarUrl(), user.getAvatarObjectKey(), user.getBio());
    }
}
