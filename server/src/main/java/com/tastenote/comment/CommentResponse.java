package com.tastenote.comment;

import com.tastenote.user.UserSummary;

import java.time.LocalDateTime;
import java.util.List;

public record CommentResponse(
        Long id,
        Long noteId,
        Long parentId,
        Long rootId,
        String content,
        UserSummary author,
        LocalDateTime createdAt,
        List<CommentResponse> replies
) {
}
