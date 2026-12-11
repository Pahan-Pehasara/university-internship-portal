package com.internshipportal.placementservice.placement.security;

import com.internshipportal.placementservice.placement.client.IdentityClient;
import com.internshipportal.placementservice.placement.dto.AuthUser;
import com.internshipportal.placementservice.placement.exception.ForbiddenException;
import com.internshipportal.placementservice.placement.exception.UnauthorizedException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

// Resolves the signed-in user once per request from the IDENTITYSESSION cookie,
// using Identity's GET /api/auth/me.
@Component
@RequestScope
public class CurrentUser {

    private static final String COOKIE_NAME = "IDENTITYSESSION";

    private final HttpServletRequest request;
    private final IdentityClient identityClient;
    private AuthUser cached;

    public CurrentUser(HttpServletRequest request, IdentityClient identityClient) {
        this.request = request;
        this.identityClient = identityClient;
    }

    public String sessionCookie() {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (COOKIE_NAME.equals(cookie.getName())
                        && cookie.getValue() != null && !cookie.getValue().isBlank()) {
                    return cookie.getValue();
                }
            }
        }
        throw new UnauthorizedException("Not signed in: IDENTITYSESSION cookie is missing");
    }

    private AuthUser user() {
        if (cached == null) {
            cached = identityClient.getCurrentUser(sessionCookie());
        }
        return cached;
    }

    public Long id() {
        return user().userId();
    }

    public String role() {
        String role = user().role();
        if (role == null || role.isBlank()) {
            throw new UnauthorizedException("Signed-in user has no role");
        }
        return role.trim().toUpperCase();
    }

    public void requireRole(String required) {
        if (!required.equalsIgnoreCase(role())) {
            throw new ForbiddenException("This action requires the " + required + " role");
        }
    }
}
