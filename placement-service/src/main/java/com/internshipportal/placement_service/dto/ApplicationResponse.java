package com.internshipportal.placement_service.dto;

import com.internshipportal.placement_service.model.Application;
import com.internshipportal.placement_service.model.ApplicationStatus;

import java.time.Instant;

public record ApplicationResponse(Long id, Long studentId, Long vacancyId,
                                  ApplicationStatus status, Instant statusUpdatedAt) {

    public static ApplicationResponse from(Application a) {
        return new ApplicationResponse(a.getId(), a.getStudentId(), a.getVacancyId(),
                a.getStatus(), a.getStatusUpdatedAt());
    }
}