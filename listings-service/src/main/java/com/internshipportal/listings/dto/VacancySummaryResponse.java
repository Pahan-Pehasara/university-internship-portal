package com.internshipportal.listings.dto;

import com.internshipportal.listings.model.Vacancy;
import com.internshipportal.listings.model.VacancyStatus;
import com.internshipportal.listings.model.WorkMode;
import java.time.LocalDate;

public record VacancySummaryResponse(
        Long id,
        Long ownerId,
        String title,
        String description,
        String requiredSkills,
        String location,
        WorkMode workMode,
        VacancyStatus status,
        LocalDate applicationDeadline
) {
    public static VacancySummaryResponse fromEntity(Vacancy v) {
        return new VacancySummaryResponse(
                v.getId(),
                v.getOwnerId(),
                v.getTitle(),
                v.getDescription(),
                v.getRequiredSkills(),
                v.getLocation(),
                v.getWorkMode(),
                v.getStatus(),
                v.getApplicationDeadline()
        );
    }
}
