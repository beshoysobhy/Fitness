package com.shmamsa.dto;

import java.time.Instant;
import com.shmamsa.model.Favorite;

public record FavoriteResponse(
        Long id,
        String title,
        String url,
        String image,
        String category,
        Instant createdAt
) {
    public static FavoriteResponse from(Favorite favorite) {
        return new FavoriteResponse(
                favorite.getId(),
                favorite.getTitle(),
                favorite.getUrl(),
                favorite.getImage(),
                favorite.getCategory(),
                favorite.getCreatedAt()
        );
    }
}
