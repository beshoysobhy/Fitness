package com.fitness.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UpdateAccountRequest(
        @Size(min = 5, max = 20) String username,
        @Email String email,
        String avatarUrl
) {
}