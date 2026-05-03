package com.shmamsa.service;

import com.shmamsa.model.UserAccount;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import com.shmamsa.dto.SubscriptionRequest;
import com.shmamsa.dto.SubscriptionResponse;
import com.shmamsa.model.Subscription;
import com.shmamsa.repository.SubscriptionRepository;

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
