package com.shmamsa.dto;

public record FavoriteToggleResponse(
        boolean favorite,
        FavoriteResponse item
) {}
