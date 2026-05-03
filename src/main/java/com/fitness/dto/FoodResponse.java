package com.fitness.dto;

public record FoodResponse(
        String key,
        String name,
        double caloriesPer100g
) {}
