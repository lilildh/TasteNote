package com.tastenote.note;

import com.tastenote.user.UserSummary;

import java.time.LocalDateTime;
import java.util.List;

public record NoteSummaryResponse(
        Long id,
        String title,
        String content,
        String coverUrl,
        String city,
        String district,
        UserSummary author,
        ShopResponse shop,
        List<String> tags,
        Integer likeCount,
        Integer favoriteCount,
        Integer commentCount,
        Double heatScore,
        LocalDateTime createdAt
) {
}
