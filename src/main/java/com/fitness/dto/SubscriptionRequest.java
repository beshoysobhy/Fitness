package com.shmamsa.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record SubscriptionRequest(
        @NotBlank @Size(max = 80) String packageName,
        @NotNull @DecimalMin("0.0") BigDecimal price,
        @NotBlank @Size(max = 20) String billingCycle
) {}
