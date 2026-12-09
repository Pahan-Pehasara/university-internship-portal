package com.internshipportal.placementservice.client;

import com.internshipportal.placementservice.exception.ListingsUnavailableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Map;

@Component
public class ListingsEligibilityClient {

    private final RestClient restClient;

    public ListingsEligibilityClient(
            RestClient.Builder builder,
            @Value("${listings.service.base-url:http://localhost:8082}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    public boolean isVacancyEligible(Long vacancyId) {
        try {
            // T04 owner (@Miruth78) එක්ක endpoint path එකයි response field එකයි confirm කරගන්න
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restClient.get()
                .uri("/api/vacancies/{id}/eligibility", vacancyId)
                .retrieve()
                .body(Map.class);

            if (response == null) {
                return false;
            }
            return Boolean.TRUE.equals(response.get("eligible"));
        } catch (RestClientException ex) {
            throw new ListingsUnavailableException("Unable to verify vacancy eligibility with listings-service", ex);
        }
    }
}