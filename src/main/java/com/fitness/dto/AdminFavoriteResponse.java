package com.fitness.dto;

import com.fitness.model.Favorite;

import java.time.Instant;

public record AdminFavoriteResponse(
        Long id,
        Long userId,
        String username,
        String email,
        String title,
        String url,
        String category,
        Instant createdAt
) {
    public static AdminFavoriteResponse from(Favorite favorite) {
        return new AdminFavoriteResponse(
                favorite.getId(),
                favorite.getUser().getId(),
                favorite.getUser().getUsername(),
                favorite.getUser().getEmail(),
                favorite.getTitle(),
                favorite.getUrl(),
                favorite.getCategory(),
                favorite.getCreatedAt()
        );
    }
}
