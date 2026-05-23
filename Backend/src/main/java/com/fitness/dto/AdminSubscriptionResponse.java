package com.fitness.dto;

import com.fitness.model.Subscription;

import java.math.BigDecimal;
import java.time.Instant;

public record AdminSubscriptionResponse(
        Long id,
        Long userId,
        String username,
        String email,
        String packageName,
        BigDecimal price,
        String billingCycle,
        String status,
        Instant startedAt
) {
    public static AdminSubscriptionResponse from(Subscription subscription) {
        return new AdminSubscriptionResponse(
                subscription.getId(),
                subscription.getUser().getId(),
                subscription.getUser().getUsername(),
                subscription.getUser().getEmail(),
                subscription.getPackageName(),
                subscription.getPrice(),
                subscription.getBillingCycle(),
                subscription.getStatus(),
                subscription.getStartedAt()
        );
    }
}
