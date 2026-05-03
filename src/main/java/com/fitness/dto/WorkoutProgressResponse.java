package com.fitness.dto;

import java.time.Instant;
import java.time.LocalDate;
import com.fitness.model.WorkoutProgress;

public record WorkoutProgressResponse(
        int completed,
        int total,
        int currentStreak,
        LocalDate lastWorkoutDate,
        double percentage,
        Instant updatedAt,
        String message
) {
    public static WorkoutProgressResponse from(WorkoutProgress progress, String message) {
        double percentage = progress.getTotal() == 0 ? 0 : Math.round((progress.getCompleted() * 100.0 / progress.getTotal()) * 10.0) / 10.0;
        return new WorkoutProgressResponse(
                progress.getCompleted(),
                progress.getTotal(),
                progress.getCurrentStreak(),
                progress.getLastWorkoutDate(),
                percentage,
                progress.getUpdatedAt(),
                message
        );
    }
}
