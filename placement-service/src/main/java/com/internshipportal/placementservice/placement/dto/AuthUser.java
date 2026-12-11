package com.internshipportal.placementservice.placement.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AuthUser(Long userId, String email, String role) {
}
