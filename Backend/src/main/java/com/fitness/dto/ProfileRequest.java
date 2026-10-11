package com.fitness.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProfileRequest(
        @DecimalMin(value = "50.0", message = "height must be at least 50 cm")
        @DecimalMax(value = "260.0", message = "height must be realistic")
        BigDecimal height,

        @DecimalMin(value = "20.0", message = "current weight must be at least 20 kg")
        @DecimalMax(value = "500.0", message = "current weight must be realistic")
        BigDecimal currentWeight,

        @DecimalMin(value = "20.0", message = "target weight must be at least 20 kg")
        @DecimalMax(value = "500.0", message = "target weight must be realistic")
        BigDecimal targetWeight,

        // MR-08: validate activityLevel to a known set of values
        @Pattern(
            regexp = "^(sedentary|lightly_active|moderately_active|very_active|extra_active)$",
            message = "activityLevel must be one of: sedentary, lightly_active, moderately_active, very_active, extra_active"
        )
        @Size(max = 40)
        String activityLevel,

        @Min(800) @Max(10000)
        Integer calorieGoal
) {}
