package com.fitness.dto;

import com.fitness.model.Role;
import com.fitness.model.UserAccount;

import java.time.Instant;

public record UserResponse(
        Long id,
        String username,
        String email,
        Role role,
        boolean active,
        String avatarUrl,
        Instant createdAt
) {
    public static UserResponse from(UserAccount user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                user.isActive(),
                user.getAvatarUrl(),
                user.getCreatedAt()
        );
    }
}