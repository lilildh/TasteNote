package com.tastenote.user;

public record UserProfileResponse(
        Long id,
        String username,
        String nickname,
        String avatarUrl,
        String bio,
        long noteCount,
        long followerCount,
        long followingCount,
        boolean followedByMe
) {
}
