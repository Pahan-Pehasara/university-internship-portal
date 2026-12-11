package com.internshipportal.placementservice.client;

import java.time.Duration;

import com.internshipportal.placementservice.exception.ListingsUnavailableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@Component
public class ListingsEligibilityClient {
    private final RestClient restClient;

    public ListingsEligibilityClient(
            @Value("${listings.service.base-url}") String baseUrl) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(2));
        requestFactory.setReadTimeout(Duration.ofSeconds(3));
        restClient = RestClient.builder().baseUrl(baseUrl).requestFactory(requestFactory).build();
    }

    public boolean isVacancyEligible(Long vacancyId) {
        try {
            EligibilityResponse response = restClient.get()
                    .uri("/api/vacancies/{id}/eligibility", vacancyId)
                    .retrieve()
                    .body(EligibilityResponse.class);
            if (response == null || response.eligible() == null) {
                throw listingsUnavailable(null);
            }
            return response.eligible();
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().equals(HttpStatus.NOT_FOUND)) {
                return false;
            }
            throw listingsUnavailable(exception);
        } catch (RestClientException exception) {
            throw listingsUnavailable(exception);
        }
    }

    private ListingsUnavailableException listingsUnavailable(RestClientException exception) {
        return new ListingsUnavailableException(
                "Unable to verify vacancy eligibility with Listings Service", exception);
    }

    private record EligibilityResponse(Boolean eligible) {}
}
