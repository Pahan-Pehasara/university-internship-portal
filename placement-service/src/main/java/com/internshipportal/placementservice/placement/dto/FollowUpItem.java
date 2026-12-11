package com.internshipportal.placementservice.placement.dto;

import com.internshipportal.placementservice.placement.model.FollowUpReason;

public record FollowUpItem(Long studentId, String fullName,
                           FollowUpReason reason, Long daysUnchanged) {
}
