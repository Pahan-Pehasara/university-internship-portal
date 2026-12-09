package com.internshipportal.placementservice.client;

import com.internshipportal.placementservice.exception.ExternalServiceUnavailableException;
import com.internshipportal.placementservice.exception.UnauthorizedException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class RestIdentitySessionClient implements IdentitySessionClient {

    private final RestClient restClient;

    public RestIdentitySessionClient(@Value("${portal.identity.base-url}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    @Override
    public AuthenticatedUser getCurrentUser(String sessionCookie) {
        if (sessionCookie == null || sessionCookie.isBlank()) {
            throw new UnauthorizedException("Login required");
        }

        AuthenticatedUser user;
        try {
            user = restClient.get()
                    .uri("/api/auth/me")
                    .header(HttpHeaders.COOKIE, sessionCookie)
                    .retrieve()
                    .body(AuthenticatedUser.class);
        } catch (HttpClientErrorException.Unauthorized exception) {
            throw new UnauthorizedException("Invalid or expired session");
        } catch (RestClientException exception) {
            throw new ExternalServiceUnavailableException(
                    "Unable to verify session with Identity Service", exception);
        }

        if (user == null) {
            throw new ExternalServiceUnavailableException("Identity Service returned no session details");
        }
        return user;
    }
}
