package com.tastenote.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @NotBlank @Size(max = 64) String nickname,
        @Size(max = 500) String avatarUrl,
        @Size(max = 500) String avatarObjectKey,
        @Size(max = 500) String bio
) {
}
