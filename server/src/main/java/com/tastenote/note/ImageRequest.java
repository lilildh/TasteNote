package com.tastenote.note;

import jakarta.validation.constraints.NotBlank;

public record ImageRequest(
        @NotBlank String imageUrl,
        @NotBlank String objectKey,
        Integer width,
        Integer height
) {
}
