package com.fitness.exception;

import java.time.Instant;
import java.util.List;

public record ApiError(
        int status,
        String message,
        List<String> details,
        Instant timestamp
) {}
