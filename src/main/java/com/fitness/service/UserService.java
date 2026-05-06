package com.fitness.service;

import com.fitness.dto.UpdateAccountRequest;
import com.fitness.dto.UserResponse;
import com.fitness.exception.ApiException;
import com.fitness.model.UserAccount;
import com.fitness.repository.UserAccountRepository;
import com.fitness.util.StringNormalizer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final AuthService authService;
    private final UserAccountRepository userRepository;

    public UserService(AuthService authService, UserAccountRepository userRepository) {
        this.authService = authService;
        this.userRepository = userRepository;
    }

    @Transactional
    public UserResponse updateMe(String authorizationHeader, UpdateAccountRequest request) {
        UserAccount user = authService.requireUser(authorizationHeader);

        if (request.username() != null && !request.username().isBlank()) {
            String username = StringNormalizer.cleanUsername(request.username());

            if (!username.equalsIgnoreCase(user.getUsername())
                    && userRepository.existsByUsernameIgnoreCase(username)) {
                throw ApiException.badRequest("Username already exists");
            }

            user.setUsername(username);
        }

        if (request.email() != null && !request.email().isBlank()) {
            String email = StringNormalizer.normalizeEmail(request.email());

            if (!email.equalsIgnoreCase(user.getEmail())
                    && userRepository.existsByEmailIgnoreCase(email)) {
                throw ApiException.badRequest("Email already exists");
            }

            user.setEmail(email);
        }

        if (request.avatarUrl() != null) {
            user.setAvatarUrl(request.avatarUrl());
        }

        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public void deleteMe(String authorizationHeader) {
        UserAccount user = authService.requireUser(authorizationHeader);
        user.setActive(false);
        userRepository.save(user);
    }
}