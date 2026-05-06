package com.fitness.dto;

import com.fitness.model.FoodDiaryItem;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FoodDiaryItemResponse(
        Long id,
        Long foodId,
        String foodName,
        LocalDate diaryDate,
        BigDecimal grams,
        BigDecimal totalCalories
) {
    public static FoodDiaryItemResponse from(FoodDiaryItem item) {
        return new FoodDiaryItemResponse(
                item.getId(),
                item.getFood().getId(),
                item.getFood().getName(),
                item.getDiaryDate(),
                item.getGrams(),
                item.getTotalCalories()
        );
    }
}