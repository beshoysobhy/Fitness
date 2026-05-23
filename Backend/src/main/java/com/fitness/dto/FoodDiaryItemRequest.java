package com.fitness.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FoodDiaryItemRequest(
        @NotNull Long foodId,
        @NotNull LocalDate diaryDate,
        @NotNull @DecimalMin("1.0") BigDecimal grams
) {
}