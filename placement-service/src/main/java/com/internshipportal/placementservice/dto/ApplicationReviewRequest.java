package com.internshipportal.placementservice.dto;

import jakarta.validation.constraints.Size;

public record ApplicationReviewRequest(
        @Size(max = 500, message = "Recruiter note must not exceed 500 characters")
        String note
) {
}
