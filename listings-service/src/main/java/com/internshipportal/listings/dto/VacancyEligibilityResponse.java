package com.internshipportal.listings.dto;

import com.internshipportal.listings.model.VacancyStatus;
import java.time.LocalDate;

public record VacancyEligibilityResponse(
        Long vacancyId,
        Long ownerId,
        VacancyStatus status,
        LocalDate deadline,
        boolean eligible,
        String reason
) {}
