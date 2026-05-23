package com.fitness.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FavoriteRequest(
        @NotBlank @Size(max = 160) String title,
        @NotBlank @Size(max = 200) String url,
        @Size(max = 255) String image,
        @Size(max = 40) String category
) {}
