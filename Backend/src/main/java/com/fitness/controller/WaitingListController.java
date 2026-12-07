package com.fitness.controller;

import com.fitness.dto.AdminWaitingListResponse;
import com.fitness.dto.WaitingListRequest;
import com.fitness.dto.WaitingListResponse;
import com.fitness.model.UserAccount;
import com.fitness.repository.SubscriptionWaitingListRepository;
import com.fitness.service.AuthService;
import com.fitness.service.WaitingListService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * MR-11 (Enhancement): Waiting List Management
 *
 * When a subscription package is full, a user can join its waiting list.
 * When a subscribed user cancels, the system promotes the first eligible
 * user on the waiting list (status changes from WAITING → PROMOTED).
 *
 * Endpoints:
 *   GET    /api/waitinglist/me        — view my waiting list entries
 *   POST   /api/waitinglist           — join a package's waiting list
 *   DELETE /api/waitinglist/{id}      — leave the waiting list
 */
@RestController
@RequestMapping("/api/waitinglist")
public class WaitingListController {

    private final AuthService authService;
    private final WaitingListService waitingListService;
    private final SubscriptionWaitingListRepository waitingListRepository;

    public WaitingListController(AuthService authService, WaitingListService waitingListService,
                                  SubscriptionWaitingListRepository waitingListRepository) {
        this.authService = authService;
        this.waitingListService = waitingListService;
        this.waitingListRepository = waitingListRepository;
    }

    @GetMapping("/me")
    public List<WaitingListResponse> getMyEntries(
            @RequestHeader("Authorization") String authorizationHeader) {
        UserAccount user = authService.requireUser(authorizationHeader);
        return waitingListService.getMyEntries(user);
    }

    @PostMapping
    public ResponseEntity<WaitingListResponse> join(
            @RequestHeader("Authorization") String authorizationHeader,
            @Valid @RequestBody WaitingListRequest request) {
        UserAccount user = authService.requireUser(authorizationHeader);
        WaitingListResponse response = waitingListService.join(user, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> leave(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable Long id) {
        UserAccount user = authService.requireUser(authorizationHeader);
        waitingListService.leave(user, id);
        return ResponseEntity.noContent().build();
    }

    /** MR-14: admin view — all waiting list entries ordered by package then position. */
    @GetMapping("/admin/all")
    public List<AdminWaitingListResponse> adminGetAll(
            @RequestHeader("Authorization") String authorizationHeader) {
        authService.requireAdmin(authorizationHeader);
        return waitingListRepository.findAllByOrderByPackageNameAscPositionAsc()
                .stream()
                .map(AdminWaitingListResponse::from)
                .toList();
    }
}
