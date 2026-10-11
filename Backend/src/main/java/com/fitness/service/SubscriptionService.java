package com.fitness.service;

import com.fitness.model.UserAccount;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import com.fitness.dto.SubscriptionRequest;
import com.fitness.dto.SubscriptionResponse;
import com.fitness.exception.ApiException;
import com.fitness.model.Subscription;
import com.fitness.repository.SubscriptionRepository;
import com.fitness.repository.SubscriptionWaitingListRepository;

@Service
public class SubscriptionService {
    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionWaitingListRepository waitingListRepository;
    private final WaitingListService waitingListService;

    public SubscriptionService(SubscriptionRepository subscriptionRepository,
                               SubscriptionWaitingListRepository waitingListRepository,
                               WaitingListService waitingListService) {
        this.subscriptionRepository = subscriptionRepository;
        this.waitingListRepository = waitingListRepository;
        this.waitingListService = waitingListService;
    }

    @Transactional(readOnly = true)
    public List<SubscriptionResponse> getUserSubscriptions(UserAccount user) {
        return subscriptionRepository.findByUserIdOrderByStartedAtDesc(user.getId()).stream()
                .map(SubscriptionResponse::from)
                .toList();
    }

    @Transactional
    public SubscriptionResponse create(UserAccount user, SubscriptionRequest request) {
        String pkg = request.packageName();

        // MR-03: prevent duplicate active subscription for the same package
        subscriptionRepository
                .findFirstByUserIdAndStatusOrderByStartedAtDesc(user.getId(), "ACTIVE")
                .filter(existing -> existing.getPackageName().equalsIgnoreCase(pkg))
                .ifPresent(existing -> {
                    throw ApiException.badRequest("You already have an active subscription for this package");
                });

        // MR-11: enforce package capacity — redirect to waiting list if full
        int capacity = WaitingListService.capacityFor(pkg);
        int activeCount = (int) subscriptionRepository.findAllByOrderByStartedAtDesc()
                .stream()
                .filter(s -> s.getPackageName().equalsIgnoreCase(pkg) && "ACTIVE".equals(s.getStatus()))
                .count();
        if (activeCount >= capacity) {
            throw ApiException.badRequest(
                    "This package is currently full (capacity: " + capacity + "). " +
                    "Please join the waiting list at POST /api/waitinglist");
        }

        Subscription subscription = new Subscription();
        subscription.setUser(user);
        subscription.setPackageName(pkg);
        subscription.setPrice(request.price());
        subscription.setBillingCycle(request.billingCycle().toUpperCase());
        subscription.setStatus("ACTIVE");
        return SubscriptionResponse.from(subscriptionRepository.save(subscription));
    }

    @Transactional
    public SubscriptionResponse cancel(UserAccount user, Long subscriptionId) {
        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> ApiException.notFound("Subscription not found"));

        if (!subscription.getUser().getId().equals(user.getId())) {
            throw ApiException.forbidden("You cannot cancel another user's subscription");
        }

        if ("CANCELLED".equals(subscription.getStatus())) {
            throw ApiException.badRequest("Subscription is already cancelled");
        }

        subscription.setStatus("CANCELLED");
        SubscriptionResponse response = SubscriptionResponse.from(subscriptionRepository.save(subscription));

        // MR-11: when a seat frees up, promote the next person on the waiting list
        waitingListService.promoteNextInLine(subscription.getPackageName());

        return response;
    }
}
