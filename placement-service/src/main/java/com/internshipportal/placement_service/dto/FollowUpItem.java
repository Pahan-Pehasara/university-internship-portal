package com.internshipportal.placement_service.dto;

import com.internshipportal.placement_service.model.FollowUpReason;

public record FollowUpItem(Long studentId, String fullName,
                           FollowUpReason reason, Long daysUnchanged) {
}