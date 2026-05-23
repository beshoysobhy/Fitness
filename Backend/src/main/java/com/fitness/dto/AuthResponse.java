package com.fitness.dto;

public record AuthResponse(
        String token,
        UserResponse user
) {}
