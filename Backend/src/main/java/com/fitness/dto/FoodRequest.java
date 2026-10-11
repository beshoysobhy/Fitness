package com.fitness.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record FoodRequest(
        @NotBlank String name,
        @NotNull @DecimalMin("0.0") BigDecimal caloriesPer100g,
        @NotNull @DecimalMin("0.0") BigDecimal proteinPer100g,
        @NotNull @DecimalMin("0.0") BigDecimal carbsPer100g,
        @NotNull @DecimalMin("0.0") BigDecimal fatPer100g,
        String category
) {
}