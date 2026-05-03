package com.fitness.service;

import com.fitness.model.UserAccount;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import com.fitness.dto.SubscriptionRequest;
import com.fitness.dto.SubscriptionResponse;
import com.fitness.model.Subscription;
import com.fitness.repository.SubscriptionRepository;

@Service
public class SubscriptionService {
    private final SubscriptionRepository subscriptionRepository;

    public SubscriptionService(SubscriptionRepository subscriptionRepository) {
        this.subscriptionRepository = subscriptionRepository;
    }

    @Transactional(readOnly = true)
    public List<SubscriptionResponse> getUserSubscriptions(UserAccount user) {
        return subscriptionRepository.findByUserIdOrderByStartedAtDesc(user.getId()).stream()
                .map(SubscriptionResponse::from)
                .toList();
    }

    @Transactional
    public SubscriptionResponse create(UserAccount user, SubscriptionRequest request) {
        Subscription subscription = new Subscription();
        subscription.setUser(user);
        subscription.setPackageName(request.packageName());
        subscription.setPrice(request.price());
        subscription.setBillingCycle(request.billingCycle().toUpperCase());
        subscription.setStatus("ACTIVE");
        return SubscriptionResponse.from(subscriptionRepository.save(subscription));
    }
}
