package com.internshipportal.placementservice.client;

import java.time.LocalDate;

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
