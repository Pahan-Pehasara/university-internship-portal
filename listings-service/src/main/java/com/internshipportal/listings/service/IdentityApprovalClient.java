
package com.internshipportal.listings.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class IdentityApprovalClient {

    private final RestClient restClient;
    private final String apiKey;

    public IdentityApprovalClient(
            @Value("${portal.identity.base-url}") String baseUrl,
            @Value("${portal.identity.api-key}") String apiKey) {
        this.apiKey = apiKey;
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public boolean isRecruiterApproved(Long userId) {
        if (apiKey.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE, "Recruiter approval lookup is not configured");
        }

        ApprovalResponse response;
        try {
            response = restClient.get()
                    .uri("/api/auth/recruiters/{userId}/approval-status", userId)
                    .header("X-Listings-Api-Key", apiKey)
                    .retrieve()
                    .body(ApprovalResponse.class);
        } catch (RestClientException exception) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to verify recruiter approval with Identity Service",
                    exception);
        }

        if (response == null || response.userId() != userId
                || response.recruiterApprovalStatus() == null || response.recruiterApprovalStatus().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE, "Identity Service returned invalid recruiter approval details");
        }
        return "APPROVED".equals(response.recruiterApprovalStatus());
    }

    private record ApprovalResponse(
            long userId,
            String recruiterApprovalStatus) {
    }
}
