package com.internshipportal.identity.account;

import java.util.Objects;

public final class Account {

    private final long userId;
    private final String email;
    private final String passwordHash;
    private final Role role;
    private volatile RecruiterApprovalStatus recruiterApprovalStatus;

    public Account(long userId, String email, String passwordHash, Role role) {
        this.userId = userId;
        this.email = Objects.requireNonNull(email, "Email is required");
        this.passwordHash = Objects.requireNonNull(passwordHash, "Password hash is required");
        this.role = Objects.requireNonNull(role, "Role is required");
        this.recruiterApprovalStatus = role == Role.RECRUITER
                ? RecruiterApprovalStatus.PENDING
                : RecruiterApprovalStatus.NOT_REQUIRED;
    }

    public long getUserId() {
        return userId;
    }

    public String getEmail() {
        return email;
    }

    String getPasswordHash() {
        return passwordHash;
    }

    public Role getRole() {
        return role;
    }

    public RecruiterApprovalStatus getRecruiterApprovalStatus() {
        return recruiterApprovalStatus;
    }
    void approveRecruiter() {
    if (role != Role.RECRUITER) {
        throw new IllegalStateException("Only recruiter accounts can be approved");
    }

    recruiterApprovalStatus = RecruiterApprovalStatus.APPROVED;
}
}