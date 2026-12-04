
package com.internshipportal.listings.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

@Component
public class IdentitySessionClient {

    private final RestClient restClient;

    public IdentitySessionClient(
            @Value("${portal.identity.base-url}") String baseUrl) {

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public AuthenticatedUser getCurrentUser(String sessionCookie) {

        if (sessionCookie == null || sessionCookie.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Login required");
        }

        try {
            AuthenticatedUser user = restClient.get()
                    .uri("/api/auth/me")
                    .header(HttpHeaders.COOKIE, sessionCookie)
                    .retrieve()
                    .body(AuthenticatedUser.class);

            if (user == null) {
                throw new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Invalid session");
            }

            return user;

        } catch (ResponseStatusException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to verify session with Identity Service",
                    exception);
        }
    }

    public record AuthenticatedUser(
            long userId,
            String email,
            String role,
            String recruiterApprovalStatus) {
    }
}
