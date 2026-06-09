package com.tastenote.note;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateNoteRequest(
        @NotBlank @Size(max = 120) String title,
        @NotBlank @Size(max = 5000) String content,
        @NotBlank @Size(max = 64) String city,
        @Size(max = 64) String district,
        @Valid ShopRequest shop,
        @NotEmpty @Size(max = 9) List<@Valid ImageRequest> images,
        @Size(max = 10) List<@Size(max = 64) String> tags
) {
}
