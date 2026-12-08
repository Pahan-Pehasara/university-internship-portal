package com.internshipportal.placementservice.dto;

import java.time.Instant;

public record ApplicationResponse(
    Long id,
    String studentId,
    Long vacancyId,
    String status,
    Instant createdAt
) {}