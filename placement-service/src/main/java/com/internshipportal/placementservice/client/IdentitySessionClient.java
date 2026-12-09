package com.internshipportal.placementservice.client;

/**
 * Abstraction for resolving the currently authenticated user from Identity Service.
 */
public interface IdentitySessionClient {

    AuthenticatedUser getCurrentUser(String sessionCookie);

    record AuthenticatedUser(
            long userId,
            String email,
            String role,
            String recruiterApprovalStatus
    ) {
    }
}
