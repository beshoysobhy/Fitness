package com.fitness.dto;

import com.fitness.validation.customAnnotation.ValidPassword;
import jakarta.validation.constraints.NotBlank;

public record ResetPasswordRequest(
        @NotBlank String token,
        @NotBlank @ValidPassword String newPassword
) {
}