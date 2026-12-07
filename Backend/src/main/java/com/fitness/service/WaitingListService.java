package com.fitness.service;

import com.fitness.dto.WaitingListRequest;
import com.fitness.dto.WaitingListResponse;
import com.fitness.exception.ApiException;
import com.fitness.model.SubscriptionWaitingList;
import com.fitness.model.UserAccount;
import com.fitness.repository.SubscriptionRepository;
import com.fitness.repository.SubscriptionWaitingListRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class WaitingListService {

    /** Maximum number of active subscriptions allowed per package. */
    private static final Map<String, Integer> PACKAGE_CAPACITY = Map.of(
            "basic",   10,
            "premium",  5,
            "elite",    3
    );

    private final SubscriptionWaitingListRepository waitingListRepository;
    private final SubscriptionRepository activeSubscriptionRepository;

    public WaitingListService(SubscriptionWaitingListRepository waitingListRepository,
                              SubscriptionRepository activeSubscriptionRepository) {
        this.waitingListRepository = waitingListRepository;
        this.activeSubscriptionRepository = activeSubscriptionRepository;
    }

    public static int capacityFor(String packageName) {
        return PACKAGE_CAPACITY.getOrDefault(packageName.toLowerCase(), Integer.MAX_VALUE);
    }

    @Transactional(readOnly = true)
    public List<WaitingListResponse> getMyEntries(UserAccount user) {
        return waitingListRepository.findByUserIdOrderByJoinedAtDesc(user.getId())
                .stream()
                .map(WaitingListResponse::from)
                .toList();
    }

    @Transactional
    public WaitingListResponse join(UserAccount user, WaitingListRequest request) {
        String pkg = request.packageName().trim();

        // block users who already hold an active subscription for this package
        if (activeSubscriptionRepository.existsByUserIdAndPackageNameIgnoreCaseAndStatus(user.getId(), pkg, "ACTIVE")) {
            throw ApiException.badRequest("You already have an active subscription for this package");
        }

        // prevent joining the same list twice
        if (waitingListRepository.existsByUserIdAndPackageNameAndStatus(user.getId(), pkg, "WAITING")) {
            throw ApiException.badRequest("You are already on the waiting list for this package");
        }

        int nextPosition = waitingListRepository
                .findMaxPositionByPackageName(pkg)
                .map(max -> max + 1)
                .orElse(1);

        SubscriptionWaitingList entry = new SubscriptionWaitingList();
        entry.setUser(user);
        entry.setPackageName(pkg);
        entry.setPosition(nextPosition);
        entry.setStatus("WAITING");

        return WaitingListResponse.from(waitingListRepository.save(entry));
    }

    @Transactional
    public void leave(UserAccount user, Long entryId) {
        SubscriptionWaitingList entry = waitingListRepository.findById(entryId)
                .orElseThrow(() -> ApiException.notFound("Waiting list entry not found"));

        if (!entry.getUser().getId().equals(user.getId())) {
            throw ApiException.forbidden("You cannot remove another user from the waiting list");
        }

        if (!"WAITING".equals(entry.getStatus())) {
            throw ApiException.badRequest("Entry is no longer in WAITING status");
        }

        entry.setStatus("CANCELLED");
        waitingListRepository.save(entry);
    }

    /** Promote the first person on the waiting list when a seat opens up. */
    @Transactional
    public void promoteNextInLine(String packageName) {
        waitingListRepository
                .findFirstByPackageNameAndStatusOrderByPositionAsc(packageName, "WAITING")
                .ifPresent(entry -> {
                    entry.setStatus("PROMOTED");
                    waitingListRepository.save(entry);
                });
    }
}
