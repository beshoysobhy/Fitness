package com.fitness.dto;

import jakarta.validation.constraints.NotBlank;

public record WaitingListRequest(
        @NotBlank String packageName
) {}
