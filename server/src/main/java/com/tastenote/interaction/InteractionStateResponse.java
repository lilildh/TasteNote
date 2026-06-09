package com.tastenote.interaction;

public record InteractionStateResponse(Long noteId, boolean active, Integer likeCount, Integer favoriteCount, Integer commentCount) {
}
