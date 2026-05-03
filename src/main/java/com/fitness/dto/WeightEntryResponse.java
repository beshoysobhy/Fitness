package com.fitness.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import com.fitness.model.WeightEntry;

public record WeightEntryResponse(
        Long id,
        LocalDate date,
        BigDecimal weight,
        Instant updatedAt
) {
    public static WeightEntryResponse from(WeightEntry entry) {
        return new WeightEntryResponse(entry.getId(), entry.getEntryDate(), entry.getWeight(), entry.getUpdatedAt());
    }
}
