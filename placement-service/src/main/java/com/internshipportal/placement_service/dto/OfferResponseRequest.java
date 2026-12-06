package com.internshipportal.placement_service.dto;

import com.internshipportal.placement_service.model.OfferDecision;
import jakarta.validation.constraints.NotNull;

public record OfferResponseRequest(
        @NotNull(message = "decision is required") OfferDecision decision) {
}