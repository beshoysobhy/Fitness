package com.shmamsa.dto;

public record FoodResponse(
        String key,
        String name,
        double caloriesPer100g
) {}
