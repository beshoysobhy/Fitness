package com.shmamsa.dto;

import java.time.Instant;
import com.shmamsa.model.PhotoType;
import com.shmamsa.model.ProgressPhoto;

public record PhotoResponse(
        PhotoType type,
        String dataUrl,
        Instant updatedAt
) {
    public static PhotoResponse from(ProgressPhoto photo) {
        return new PhotoResponse(photo.getType(), photo.getDataUrl(), photo.getUpdatedAt());
    }
}
