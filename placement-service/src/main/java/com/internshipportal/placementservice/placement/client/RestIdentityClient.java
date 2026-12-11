package com.internshipportal.placementservice.placement.client;

import com.internshipportal.placementservice.placement.dto.AuthUser;
import com.internshipportal.placementservice.placement.dto.StudentSummary;
import com.internshipportal.placementservice.placement.exception.ForbiddenException;
import com.internshipportal.placementservice.placement.exception.ServiceUnavailableException;
import com.internshipportal.placementservice.placement.exception.UnauthorizedException;
import org.springframework.beans.factory.annotation.Value;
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
public class RestIdentityClient implements IdentityClient {

    private static final String COOKIE_NAME = "IDENTITYSESSION";

    private final RestClient rest;

    public RestIdentityClient(
            @Value("${portal.identity.base-url}") String baseUrl) {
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
            if (user == null || user.userId() == null || user.userId() <= 0
                    || user.role() == null || user.role().isBlank()) {
                throw new ServiceUnavailableException("Identity returned incomplete user details");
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
            if (result == null) {
                throw new ServiceUnavailableException("Identity returned no cohort data");
            }
            return result;
        } catch (HttpClientErrorException.Unauthorized e) {
            throw new UnauthorizedException("Session is invalid or expired");
        } catch (HttpClientErrorException.Forbidden e) {
            throw new ForbiddenException("Only coordinators can access the student cohort");
        } catch (RestClientException e) {
            throw new ServiceUnavailableException("Identity service is unavailable. Try again later.");
        }
    }
}
