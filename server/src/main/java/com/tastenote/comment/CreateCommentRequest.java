package com.tastenote.comment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCommentRequest(Long parentId, @NotBlank @Size(max = 1000) String content) {
}
