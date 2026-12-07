package com.fitness.dto;

import com.fitness.model.SubscriptionWaitingList;

import java.time.Instant;

public record AdminWaitingListResponse(
        Long id,
        String username,
        String email,
        String packageName,
        int position,
        String status,
        Instant joinedAt
) {
    public static AdminWaitingListResponse from(SubscriptionWaitingList e) {
        return new AdminWaitingListResponse(
                e.getId(),
                e.getUser().getUsername(),
                e.getUser().getEmail(),
                e.getPackageName(),
                e.getPosition(),
                e.getStatus(),
                e.getJoinedAt()
        );
    }
}
