package com.shmamsa.dto;

import java.math.BigDecimal;
import java.time.Instant;
import com.shmamsa.model.Subscription;

public record SubscriptionResponse(
        Long id,
        String packageName,
        BigDecimal price,
        String billingCycle,
        String status,
        Instant startedAt
) {
    public static SubscriptionResponse from(Subscription subscription) {
        return new SubscriptionResponse(
                subscription.getId(),
                subscription.getPackageName(),
                subscription.getPrice(),
                subscription.getBillingCycle(),
                subscription.getStatus(),
                subscription.getStartedAt()
        );
    }
}
