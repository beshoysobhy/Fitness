package com.fitness.dto;

public record ForgotPasswordResponse(
        String message,
        String resetTokenForTesting
) {
}