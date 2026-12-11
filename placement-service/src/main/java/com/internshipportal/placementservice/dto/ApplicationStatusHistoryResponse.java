package com.internshipportal.placementservice.dto;

import com.internshipportal.placementservice.model.ApplicationStatus;
import com.internshipportal.placementservice.model.ApplicationStatusHistory;

import java.time.Instant;

public record ApplicationStatusHistoryResponse(
        Long id,
        Long applicationId,
        ApplicationStatus fromStatus,
        ApplicationStatus toStatus,
        Long changedBy,
        String note,
        Instant changedAt
) {
    public static ApplicationStatusHistoryResponse from(ApplicationStatusHistory history) {
        return new ApplicationStatusHistoryResponse(
                history.getId(),
                history.getApplicationId(),
                history.getFromStatus(),
                history.getToStatus(),
                history.getChangedBy(),
                history.getNote(),
                history.getCreatedAt()
        );
    }
}
