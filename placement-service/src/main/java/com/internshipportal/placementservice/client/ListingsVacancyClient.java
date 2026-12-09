package com.internshipportal.placementservice.client;

import java.time.LocalDate;

/**
 * Abstraction for querying vacancy metadata and ownership from Listings Service.
 */
public interface ListingsVacancyClient {

    VacancyDetails getVacancyDetails(Long vacancyId);

    record VacancyDetails(
            Long vacancyId,
            Long ownerId,
            String status,
            LocalDate deadline,
            boolean eligible,
            String reason
    ) {
    }
}
