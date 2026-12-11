package com.internshipportal.placementservice.placement.dto;

import com.internshipportal.placementservice.model.InternshipApplication;

import java.time.Instant;

public record ApplicationResponse(Long id, String studentId, Long vacancyId,
                                  String status, Instant statusUpdatedAt) {

    public static ApplicationResponse from(InternshipApplication a) {
        Instant lastChange = a.getStatusUpdatedAt() != null ? a.getStatusUpdatedAt() : a.getCreatedAt();
        return new ApplicationResponse(a.getId(), a.getStudentId(), a.getVacancyId(),
                a.getStatus(), lastChange);
    }
}
