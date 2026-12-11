package com.internshipportal.placementservice.client;

import com.internshipportal.placementservice.exception.ExternalServiceUnavailableException;
import com.internshipportal.placementservice.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;

@Component
public class RestListingsVacancyClient implements ListingsVacancyClient {

    private final RestClient restClient;

    public RestListingsVacancyClient(@Value("${portal.listings.base-url}") String baseUrl) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(2));
        requestFactory.setReadTimeout(Duration.ofSeconds(3));
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }

    @Override
    public VacancyDetails getVacancyDetails(Long vacancyId) {
        VacancyDetails details;
        try {
            details = restClient.get()
                    .uri("/api/vacancies/{vacancyId}/eligibility", vacancyId)
                    .retrieve()
                    .body(VacancyDetails.class);
        } catch (HttpClientErrorException.NotFound exception) {
            throw new ResourceNotFoundException("Vacancy not found: " + vacancyId);
        } catch (RestClientException exception) {
            throw new ExternalServiceUnavailableException(
                    "Unable to verify vacancy ownership with Listings Service", exception);
        }

        if (details == null || details.ownerId() == null) {
            throw new ExternalServiceUnavailableException("Listings Service returned incomplete vacancy details");
        }
        return details;
    }
}
