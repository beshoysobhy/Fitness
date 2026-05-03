package com.shmamsa.dto;

public record AdminSummaryResponse(
        long users,
        long contactMessages,
        long newContactMessages,
        long favorites,
        long subscriptions,
        long weightEntries
) {}
