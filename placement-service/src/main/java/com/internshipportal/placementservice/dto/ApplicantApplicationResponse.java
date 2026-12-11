package com.internshipportal.placementservice.dto;

import com.internshipportal.placementservice.model.ApplicationStatus;
import com.internshipportal.placementservice.model.InternshipApplication;

import java.time.Instant;

public record ApplicantApplicationResponse(
        Long id,
        String studentId,
        Long vacancyId,
        ApplicationStatus status,
        String recruiterNote,
        Instant createdAt,
        Instant statusUpdatedAt
) {
    public static ApplicantApplicationResponse from(InternshipApplication application) {
        return new ApplicantApplicationResponse(
                application.getId(),
                application.getStudentId(),
                application.getVacancyId(),
                application.getStatusEnum(),
                application.getRecruiterNote(),
                application.getCreatedAt(),
                application.getStatusUpdatedAt()
        );
    }
}
