package com.fitness.dto;

import com.fitness.model.WorkoutLog;

import java.time.Instant;
import java.time.LocalDate;

public record WorkoutLogResponse(
        Long id,
        String workoutName,
        LocalDate workoutDate,
        Integer durationMinutes,
        Integer caloriesBurned,
        String notes,
        Instant createdAt
) {
    public static WorkoutLogResponse from(WorkoutLog log) {
        return new WorkoutLogResponse(
                log.getId(),
                log.getWorkoutName(),
                log.getWorkoutDate(),
                log.getDurationMinutes(),
                log.getCaloriesBurned(),
                log.getNotes(),
                log.getCreatedAt()
        );
    }
}