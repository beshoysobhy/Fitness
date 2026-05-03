package com.shmamsa.dto;

public record PlanResponse(
        String key,
        String title,
        String category,
        String goal,
        String difficulty,
        int durationDays,
        String url,
        String image
) {}
