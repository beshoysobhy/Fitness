package com.fitness.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public record FoodRequest(
        @NotBlank String name,
        @DecimalMin("0.0") BigDecimal caloriesPer100g,
        @DecimalMin("0.0") BigDecimal proteinPer100g,
        @DecimalMin("0.0") BigDecimal carbsPer100g,
        @DecimalMin("0.0") BigDecimal fatPer100g,
        String category
) {
}