package com.fitness.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record WorkoutLogRequest(

        @NotBlank(message = "Workout name is required")
        @Size(max = 120, message = "Workout name must be less than 120 characters")
        String workoutName,

        @NotNull(message = "Workout date is required")
        LocalDate workoutDate,

        @NotNull(message = "Duration is required")
        @Min(value = 1, message = "Duration must be at least 1 minute")
        @Max(value = 1000, message = "Duration is too long")
        Integer durationMinutes,

        @Min(value = 0, message = "Calories cannot be negative")
        @Max(value = 10000, message = "Calories value is too high")
        Integer caloriesBurned,

        @Size(max = 1000, message = "Notes must be less than 1000 characters")
        String notes
) {
}