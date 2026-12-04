
package com.internshipportal.listings.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Component
public class IdentityApprovalClient {

    private final RestClient restClient;

    public IdentityApprovalClient(
            @Value("${portal.identity.base-url}") String baseUrl,
            @Value("${portal.identity.api-key}") String apiKey) {

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("X-Listings-Api-Key", apiKey)
                .build();
    }

    public boolean isRecruiterApproved(Long userId) {
        try {
            ApprovalResponse response = restClient.get()
                    .uri("/api/auth/recruiters/{userId}/approval-status", userId)
                    .retrieve()
                    .body(ApprovalResponse.class);

            return response != null
                    && response.userId() == userId
                    && "APPROVED".equals(response.recruiterApprovalStatus());

        } catch (Exception exception) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to verify recruiter approval with Identity Service",
                    exception);
        }
    }

    private record ApprovalResponse(
            long userId,
            String recruiterApprovalStatus) {
    }
}
