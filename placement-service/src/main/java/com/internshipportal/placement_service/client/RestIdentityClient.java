package com.internshipportal.placement_service.client;

import com.internshipportal.placement_service.dto.AuthUser;
import com.internshipportal.placement_service.dto.StudentSummary;
import com.internshipportal.placement_service.exception.ServiceUnavailableException;
import com.internshipportal.placement_service.exception.UnauthorizedException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.util.List;

@Component
@Profile("!mock")
public class RestIdentityClient implements IdentityClient {

    private static final String COOKIE_NAME = "IDENTITYSESSION";

    private final RestClient rest;

    public RestIdentityClient(
            @Value("${identity.base-url:http://localhost:8081}") String baseUrl) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(2));
        factory.setReadTimeout(Duration.ofSeconds(3));
        this.rest = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }

    @Override
    public AuthUser getCurrentUser(String sessionCookie) {
        try {
            AuthUser user = rest.get()
                    .uri("/api/auth/me")
                    .header(HttpHeaders.COOKIE, COOKIE_NAME + "=" + sessionCookie)
                    .retrieve()
                    .body(AuthUser.class);
            if (user == null) {
                throw new UnauthorizedException("Not signed in");
            }
            return user;
        } catch (HttpClientErrorException.Unauthorized e) {
            throw new UnauthorizedException("Session is invalid or expired");
        } catch (RestClientException e) {
            throw new ServiceUnavailableException("Identity service is unavailable. Try again later.");
        }
    }

    @Override
    public List<StudentSummary> getStudents(String sessionCookie) {
        try {
            List<StudentSummary> result = rest.get()
                    .uri("/api/internal/students")
                    .header(HttpHeaders.COOKIE, COOKIE_NAME + "=" + sessionCookie)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<StudentSummary>>() {});
            return result == null ? List.of() : result;
        } catch (RestClientException e) {
            throw new ServiceUnavailableException("Identity service is unavailable. Try again later.");
        }
    }
}