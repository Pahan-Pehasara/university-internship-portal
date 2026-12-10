package com.internshipportal.placementservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateApplicationRequest(
    @NotNull(message = "vacancyId is required")
    @Positive(message = "vacancyId must be positive")
    Long vacancyId
) {}