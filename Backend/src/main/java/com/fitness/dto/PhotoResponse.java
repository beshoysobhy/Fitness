package com.fitness.dto;

import java.time.Instant;
import com.fitness.model.PhotoType;
import com.fitness.model.ProgressPhoto;

public record PhotoResponse(
        PhotoType type,
        String dataUrl,
        Instant updatedAt
) {
    public static PhotoResponse from(ProgressPhoto photo) {
        return new PhotoResponse(photo.getType(), photo.getDataUrl(), photo.getUpdatedAt());
    }
}
