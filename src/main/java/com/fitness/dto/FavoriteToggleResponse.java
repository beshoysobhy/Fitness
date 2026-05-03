package com.fitness.dto;

public record FavoriteToggleResponse(
        boolean favorite,
        FavoriteResponse item
) {}
