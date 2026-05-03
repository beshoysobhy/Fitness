package com.shmamsa.dto;

import jakarta.validation.constraints.NotBlank;

public record PhotoRequest(
        @NotBlank String dataUrl
) {}
