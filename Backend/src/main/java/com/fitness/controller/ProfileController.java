package com.fitness.controller;

import com.fitness.service.AuthService;
import com.fitness.model.UserAccount;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.fitness.dto.ProfileRequest;
import com.fitness.dto.ProfileResponse;
import com.fitness.service.ProfileService;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {
    private final AuthService authService;
    private final ProfileService profileService;

    public ProfileController(AuthService authService, ProfileService profileService) {
        this.authService = authService;
        this.profileService = profileService;
    }

    @GetMapping
    public ProfileResponse getProfile(@RequestHeader("Authorization") String authorizationHeader) {
        UserAccount user = authService.requireUser(authorizationHeader);
        return profileService.getProfile(user);
    }

    @PutMapping
    public ProfileResponse saveProfile(@RequestHeader("Authorization") String authorizationHeader,
                                       @Valid @RequestBody ProfileRequest request) {
        UserAccount user = authService.requireUser(authorizationHeader);
        return profileService.saveProfile(user, request);
    }
}
