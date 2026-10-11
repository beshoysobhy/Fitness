package com.fitness.controller;

import com.fitness.service.AuthService;
import com.fitness.model.UserAccount;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import com.fitness.dto.SubscriptionRequest;
import com.fitness.dto.SubscriptionResponse;
import com.fitness.service.SubscriptionService;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {
    private final AuthService authService;
    private final SubscriptionService subscriptionService;

    public SubscriptionController(AuthService authService, SubscriptionService subscriptionService) {
        this.authService = authService;
        this.subscriptionService = subscriptionService;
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

    // MR-09: Perfective — cancel subscription
    @PutMapping("/{id}/cancel")
    public ResponseEntity<SubscriptionResponse> cancel(@RequestHeader("Authorization") String authorizationHeader,
                                                       @PathVariable Long id) {
        UserAccount user = authService.requireUser(authorizationHeader);
        return ResponseEntity.ok(subscriptionService.cancel(user, id));
    }
}
