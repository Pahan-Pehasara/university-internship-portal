package com.internshipportal.identity.account;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AccountTest {

    @Test
    void recruiterStartsWithPendingApproval() {
        Account account = new Account(
                1L, "recruiter@example.com", "test-hash", Role.RECRUITER);

        assertEquals(RecruiterApprovalStatus.PENDING,
                account.getRecruiterApprovalStatus());
    }

    @Test
    void studentDoesNotRequireRecruiterApproval() {
        Account account = new Account(
                2L, "student@example.com", "test-hash", Role.STUDENT);

        assertEquals(RecruiterApprovalStatus.NOT_REQUIRED,
                account.getRecruiterApprovalStatus());
    }

    @Test
    void coordinatorDoesNotRequireRecruiterApproval() {
        Account account = new Account(
                3L, "coordinator@example.com", "test-hash", Role.COORDINATOR);

        assertEquals(RecruiterApprovalStatus.NOT_REQUIRED,
                account.getRecruiterApprovalStatus());
    }
}