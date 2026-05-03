package com.shmamsa.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import com.shmamsa.validation.customAnnotation.ValidPassword;

public record RegisterRequest(
        @NotBlank @Size(min = 5, max = 20) @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "username must contain letters, numbers, or underscore only")
        String username,

        @NotBlank @Email
        String email,

        @NotBlank @ValidPassword
        String password
) {}
