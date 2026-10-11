package com.fitness.dto;

import com.fitness.model.SubscriptionWaitingList;

import java.time.Instant;

public record WaitingListResponse(
        Long id,
        String packageName,
        int position,
        String status,
        Instant joinedAt
) {
    public static WaitingListResponse from(SubscriptionWaitingList entry) {
        return new WaitingListResponse(
                entry.getId(),
                entry.getPackageName(),
                entry.getPosition(),
                entry.getStatus(),
                entry.getJoinedAt()
        );
    }
}
