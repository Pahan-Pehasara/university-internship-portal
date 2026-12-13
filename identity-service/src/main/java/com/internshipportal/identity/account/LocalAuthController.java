package com.internshipportal.identity.account;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.Locale;
import java.util.Map;
import java.util.List;
import java.security.MessageDigest;

@Profile("local-auth")
@RestController
public class LocalAuthController {

    private static final String AUTH_PATH = "/api/auth";
    private static final String SIGNED_IN_USER = "signedInUser";

    private final PasswordEncoder passwordEncoder;
    private final String listingsApiKey;
    private final Map<String, Account> accounts;

    public LocalAuthController(
            PasswordEncoder passwordEncoder,
            @Value("${portal.demo.password}") String demoPassword,
            @Value("${portal.listings.api-key:}") String listingsApiKey) {
        this.passwordEncoder = passwordEncoder;
        this.listingsApiKey = listingsApiKey;
        this.accounts = Map.of(
                "student@example.com", new Account(
                        1L, "student@example.com",
                        passwordEncoder.encode(demoPassword), Role.STUDENT),
                "recruiter@example.com", new Account(
                        2L, "recruiter@example.com",
                        passwordEncoder.encode(demoPassword), Role.RECRUITER),
                "coordinator@example.com", new Account(
                        3L, "coordinator@example.com",
                        passwordEncoder.encode(demoPassword), Role.COORDINATOR));
    }

    @PostMapping(path = AUTH_PATH + "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    public SignedInUser login(
            @RequestBody LoginRequest login, HttpServletRequest request) {
        if (login.email() == null || login.password() == null
                || login.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw invalidCredentials();
        }

        String email = login.email().trim().toLowerCase(Locale.ROOT);
        Account account = accounts.get(email);
        if (account == null
                || !passwordEncoder.matches(login.password(), account.getPasswordHash())) {
            throw invalidCredentials();
        }

        SignedInUser user = toSignedInUser(account);
        HttpSession session = request.getSession();
        request.changeSessionId();
        session.setAttribute(SIGNED_IN_USER, user);
        return user;
    }

    @GetMapping(AUTH_PATH + "/me")
    public SignedInUser me(HttpServletRequest request) {
        HttpSession session = request.getSession(false);

        if (session != null
                && session.getAttribute(SIGNED_IN_USER) instanceof SignedInUser user) {
            Account account = accounts.get(user.email());

            if (account != null) {
                return toSignedInUser(account);
            }
        }

        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
    }

    @PostMapping(AUTH_PATH + "/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);

        if (session != null) {
            session.invalidate();
        }
    }

    @GetMapping("/api/internal/students")
    public List<StudentSummary> studentCohort(HttpServletRequest request) {
        requireCoordinator(request);
        return accounts.values().stream()
                .filter(account -> account.getRole() == Role.STUDENT)
                .sorted(Comparator.comparingLong(Account::getUserId))
                .map(account -> new StudentSummary(
                        account.getUserId(), "Student " + account.getUserId(), account.getEmail()))
                .toList();
    }

    public record StudentSummary(long id, String fullName, String email) {}

    @GetMapping(AUTH_PATH + "/recruiters/pending")
    public List<SignedInUser> pendingRecruiters(HttpServletRequest request) {
        requireCoordinator(request);

        return accounts.values().stream()
                .filter(account -> account.getRole() == Role.RECRUITER)
                .filter(account -> account.getRecruiterApprovalStatus()
                        == RecruiterApprovalStatus.PENDING)
                .map(this::toSignedInUser)
                .toList();
    }

    @PostMapping(
            path = AUTH_PATH + "/recruiters/{userId}/approve",
            consumes = MediaType.APPLICATION_JSON_VALUE)
    public SignedInUser approveRecruiter(
            @PathVariable("userId") long userId, HttpServletRequest request) {
        requireCoordinator(request);

        Account recruiter = findRecruiter(userId);

        recruiter.approveRecruiter();
        return toSignedInUser(recruiter);
    }
    @GetMapping(AUTH_PATH + "/recruiters/{userId}/approval-status")
    public RecruiterApprovalResponse recruiterApprovalStatus(
            @PathVariable("userId") long userId,
            @RequestHeader(value = "X-Listings-Api-Key", required = false) String suppliedKey) {
        if (listingsApiKey.isBlank() || suppliedKey == null
                || !MessageDigest.isEqual(
                        listingsApiKey.getBytes(StandardCharsets.UTF_8),
                        suppliedKey.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        Account recruiter = findRecruiter(userId);
        return new RecruiterApprovalResponse(
                recruiter.getUserId(), recruiter.getRecruiterApprovalStatus());
    }

    private Account findRecruiter(long userId) {
        return accounts.values().stream()
                .filter(account -> account.getUserId() == userId)
                .filter(account -> account.getRole() == Role.RECRUITER)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Recruiter not found"));
    }

    public record RecruiterApprovalResponse(
            long userId, RecruiterApprovalStatus recruiterApprovalStatus) {}
    private void requireCoordinator(HttpServletRequest request) {
        if (me(request).role() != Role.COORDINATOR) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }

    private SignedInUser toSignedInUser(Account account) {
        return new SignedInUser(
                account.getUserId(),
                account.getEmail(),
                account.getRole(),
                account.getRecruiterApprovalStatus());
    }

    private ResponseStatusException invalidCredentials() {
        return new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Invalid email or password");
    }

    public record LoginRequest(String email, String password) {}

    public record SignedInUser(
            long userId, String email, Role role,
            RecruiterApprovalStatus recruiterApprovalStatus) {}
}