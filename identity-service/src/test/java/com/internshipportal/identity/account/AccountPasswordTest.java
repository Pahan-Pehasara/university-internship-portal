package com.internshipportal.identity.account;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class AccountPasswordTest {

    private static final String TEST_PASSWORD = "SamplePassword123!";

    private final PasswordEncoder passwordEncoder;

    @Autowired
    AccountPasswordTest(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Test
    void acceptsCorrectStudentPassword() {
        Account account = sampleAccount(1L, "student@example.com", Role.STUDENT);

        assertTrue(passwordEncoder.matches(TEST_PASSWORD, account.getPasswordHash()));
    }

    @Test
    void acceptsCorrectRecruiterPassword() {
        Account account = sampleAccount(2L, "recruiter@example.com", Role.RECRUITER);

        assertTrue(passwordEncoder.matches(TEST_PASSWORD, account.getPasswordHash()));
    }

    @Test
    void acceptsCorrectCoordinatorPassword() {
        Account account = sampleAccount(3L, "coordinator@example.com", Role.COORDINATOR);

        assertTrue(passwordEncoder.matches(TEST_PASSWORD, account.getPasswordHash()));
    }

    @Test
    void rejectsWrongPassword() {
        Account account = sampleAccount(1L, "student@example.com", Role.STUDENT);

        assertFalse(passwordEncoder.matches("wrong-password", account.getPasswordHash()));
    }

    private Account sampleAccount(long id, String email, Role role) {
        return new Account(id, email, passwordEncoder.encode(TEST_PASSWORD), role);
    }
}