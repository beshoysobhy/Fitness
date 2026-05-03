package com.shmamsa.dto;

public record CalorieResultResponse(
        String food,
        double grams,
        double caloriesPer100g,
        double totalCalories
) {}
