package com.internshipportal.placementservice.client;

import com.internshipportal.placementservice.exception.ExternalServiceUnavailableException;
import com.internshipportal.placementservice.exception.ForbiddenException;
import com.internshipportal.placementservice.exception.UnauthorizedException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;

@Component
public class IdentitySessionClient {
    private final RestClient restClient;

    public IdentitySessionClient(
            @Value("${portal.identity.base-url}") String baseUrl) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(2));
        requestFactory.setReadTimeout(Duration.ofSeconds(3));
        restClient = RestClient.builder().baseUrl(baseUrl).requestFactory(requestFactory).build();
    }

    public long requireStudent(String sessionCookie) {
        if (sessionCookie == null || sessionCookie.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Login required");
        }

        AuthenticatedUser user = fetchAuthenticatedUser(sessionCookie);
        if (!"STUDENT".equals(user.role())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Student access required");
        }
        return user.userId();
    }

    public long requireRecruiter(String sessionCookie) {
        if (sessionCookie == null || sessionCookie.isBlank()) {
            throw new UnauthorizedException("Login required");
        }

        AuthenticatedUser user;
        try {
            user = fetchAuthenticatedUser(sessionCookie);
        } catch (ResponseStatusException ex) {
            if (ex.getStatusCode().equals(HttpStatus.UNAUTHORIZED)) {
                throw new UnauthorizedException("Invalid or expired session");
            }
            throw new ExternalServiceUnavailableException(ex.getReason(), ex);
        }

        if (!"RECRUITER".equals(user.role())) {
            throw new ForbiddenException("Only recruiters can review applications");
        }
        return user.userId();
    }

    private AuthenticatedUser fetchAuthenticatedUser(String sessionCookie) {
        AuthenticatedUser user;
        try {
            user = restClient.get()
                    .uri("/api/auth/me")
                    .header(HttpHeaders.COOKIE, sessionCookie)
                    .retrieve()
                    .body(AuthenticatedUser.class);
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().equals(HttpStatus.UNAUTHORIZED)) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid session");
            }
            throw identityUnavailable(exception);
        } catch (RestClientException exception) {
            throw identityUnavailable(exception);
        }

        if (user == null || user.userId() == null || user.userId() <= 0
                || user.role() == null || user.role().isBlank()) {
            throw identityUnavailable(null);
        }
        return user;
    }

    private ResponseStatusException identityUnavailable(RestClientException exception) {
        return new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE, "Unable to verify session with Identity Service", exception);
    }

    public record AuthenticatedUser(Long userId, String role) {}
}
