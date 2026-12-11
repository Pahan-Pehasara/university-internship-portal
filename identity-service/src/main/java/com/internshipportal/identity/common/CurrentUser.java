package com.internshipportal.identity.common;

import com.internshipportal.identity.account.LocalAuthController;
import com.internshipportal.identity.account.Role;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/** Resolves identity only from the authenticated T01 server-side session. */
@Component
public class CurrentUser {
    private static final String SESSION_ATTRIBUTE = "signedInUser";
    public LocalAuthController.SignedInUser require(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Object value = session == null ? null : session.getAttribute(SESSION_ATTRIBUTE);
        if (!(value instanceof LocalAuthController.SignedInUser user)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please sign in first");
        }
        return user;
    }
    public LocalAuthController.SignedInUser requireStudent(HttpServletRequest request) {
        var user = require(request);
        if (user.role() != Role.STUDENT) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only students can access this resource");
        }
        return user;
    }
}
