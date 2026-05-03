package com.shmamsa.controller;

import com.shmamsa.service.AuthService;
import com.shmamsa.dto.UserResponse;
import com.shmamsa.repository.ContactMessageRepository;
import com.shmamsa.dto.ContactResponse;
import com.shmamsa.service.ContactService;
import com.shmamsa.repository.FavoriteRepository;
import com.shmamsa.repository.SubscriptionRepository;
import com.shmamsa.repository.UserAccountRepository;
import com.shmamsa.repository.WeightEntryRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import com.shmamsa.dto.AdminSummaryResponse;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final AuthService authService;
    private final UserAccountRepository userRepository;
    private final ContactMessageRepository contactRepository;
    private final FavoriteRepository favoriteRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final WeightEntryRepository weightRepository;
    private final ContactService contactService;

    public AdminController(AuthService authService,
                           UserAccountRepository userRepository,
                           ContactMessageRepository contactRepository,
                           FavoriteRepository favoriteRepository,
                           SubscriptionRepository subscriptionRepository,
                           WeightEntryRepository weightRepository,
                           ContactService contactService) {
        this.authService = authService;
        this.userRepository = userRepository;
        this.contactRepository = contactRepository;
        this.favoriteRepository = favoriteRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.weightRepository = weightRepository;
        this.contactService = contactService;
    }

    @GetMapping("/summary")
    public AdminSummaryResponse summary(@RequestHeader("Authorization") String authorizationHeader) {
        authService.requireAdmin(authorizationHeader);
        return new AdminSummaryResponse(
                userRepository.count(),
                contactRepository.count(),
                contactRepository.countByStatus("NEW"),
                favoriteRepository.count(),
                subscriptionRepository.count(),
                weightRepository.count()
        );
    }

    @GetMapping("/users")
    public List<UserResponse> users(@RequestHeader("Authorization") String authorizationHeader) {
        authService.requireAdmin(authorizationHeader);
        return userRepository.findAll().stream().map(UserResponse::from).toList();
    }

    @GetMapping("/messages")
    public List<ContactResponse> messages(@RequestHeader("Authorization") String authorizationHeader) {
        authService.requireAdmin(authorizationHeader);
        return contactService.getAll();
    }
}
