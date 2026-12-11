package com.internshipportal.placementservice.placement.dto;

import com.internshipportal.placementservice.placement.model.OfferDecision;
import jakarta.validation.constraints.NotNull;

public record OfferResponseRequest(
        @NotNull(message = "decision is required") OfferDecision decision) {
}
