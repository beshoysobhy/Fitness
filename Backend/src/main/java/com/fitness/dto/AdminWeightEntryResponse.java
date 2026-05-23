package com.fitness.dto;

import com.fitness.model.WeightEntry;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record AdminWeightEntryResponse(
        Long id,
        Long userId,
        String username,
        String email,
        LocalDate entryDate,
        BigDecimal weight,
        Instant updatedAt
) {
    public static AdminWeightEntryResponse from(WeightEntry entry) {
        return new AdminWeightEntryResponse(
                entry.getId(),
                entry.getUser().getId(),
                entry.getUser().getUsername(),
                entry.getUser().getEmail(),
                entry.getEntryDate(),
                entry.getWeight(),
                entry.getUpdatedAt()
        );
    }
}
