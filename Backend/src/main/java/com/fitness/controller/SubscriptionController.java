package com.fitness.controller;

import com.fitness.service.AuthService;
import com.fitness.model.UserAccount;
import com.fitness.service.WaitingListService;
import com.fitness.repository.SubscriptionRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import com.fitness.dto.SubscriptionRequest;
import com.fitness.dto.SubscriptionResponse;
import com.fitness.service.SubscriptionService;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {
    private final AuthService authService;
    private final SubscriptionService subscriptionService;
    private final SubscriptionRepository subscriptionRepository;

    public SubscriptionController(AuthService authService, SubscriptionService subscriptionService,
                                   SubscriptionRepository subscriptionRepository) {
        this.authService = authService;
        this.subscriptionService = subscriptionService;
        this.subscriptionRepository = subscriptionRepository;
    }

    @GetMapping("/me")
    public List<SubscriptionResponse> getMySubscriptions(@RequestHeader("Authorization") String authorizationHeader) {
        UserAccount user = authService.requireUser(authorizationHeader);
        return subscriptionService.getUserSubscriptions(user);
    }

    @PostMapping
    public SubscriptionResponse subscribe(@RequestHeader("Authorization") String authorizationHeader,
                                          @Valid @RequestBody SubscriptionRequest request) {
        UserAccount user = authService.requireUser(authorizationHeader);
        return subscriptionService.create(user, request);
    }

    /** MR-14: returns whether a package is full and how many spots remain. */
    @GetMapping("/package-status")
    public Map<String, Object> packageStatus(@RequestParam String packageName) {
        int capacity = WaitingListService.capacityFor(packageName);
        int active   = subscriptionRepository.countByPackageNameIgnoreCaseAndStatus(packageName, "ACTIVE");
        boolean full = active >= capacity;
        return Map.of("packageName", packageName, "capacity", capacity,
                      "activeCount", active, "full", full,
                      "available", Math.max(0, capacity - active));
    }

    // MR-09: Perfective — cancel subscription
    @PutMapping("/{id}/cancel")
    public ResponseEntity<SubscriptionResponse> cancel(@RequestHeader("Authorization") String authorizationHeader,
                                                       @PathVariable Long id) {
        UserAccount user = authService.requireUser(authorizationHeader);
        return ResponseEntity.ok(subscriptionService.cancel(user, id));
    }
}
