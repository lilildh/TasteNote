package com.tastenote.note;

public record ImageResponse(Long id, String imageUrl, String objectKey, Integer sortOrder, Integer width, Integer height) {
    public static ImageResponse from(NoteImageEntity image) {
        return new ImageResponse(image.getId(), image.getImageUrl(), image.getObjectKey(), image.getSortOrder(),
                image.getWidth(), image.getHeight());
    }
}
