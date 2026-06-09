package com.tastenote.note;

import com.tastenote.user.UserSummary;

import java.time.LocalDateTime;
import java.util.List;

public record NoteDetailResponse(
        Long id,
        String title,
        String content,
        String coverUrl,
        String city,
        String district,
        UserSummary author,
        ShopResponse shop,
        List<ImageResponse> images,
        List<String> tags,
        Integer likeCount,
        Integer favoriteCount,
        Integer commentCount,
        boolean liked,
        boolean favorited,
        boolean followedAuthor,
        Double heatScore,
        LocalDateTime createdAt
) {
}
