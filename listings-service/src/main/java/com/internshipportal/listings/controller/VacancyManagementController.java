
package com.internshipportal.listings.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.internshipportal.listings.model.Vacancy;
import com.internshipportal.listings.service.IdentitySessionClient;
import com.internshipportal.listings.service.VacancyManagementService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/vacancies")
public class VacancyManagementController {

    private final VacancyManagementService managementService;
    private final IdentitySessionClient identitySessionClient;

    public VacancyManagementController(
            VacancyManagementService managementService,
            IdentitySessionClient identitySessionClient) {

        this.managementService = managementService;
        this.identitySessionClient = identitySessionClient;
    }

    // Verify logged-in user is a recruiter
    private Long getRecruiterId(String sessionCookie) {

        IdentitySessionClient.AuthenticatedUser user =
                identitySessionClient.getCurrentUser(sessionCookie);

        if (!"RECRUITER".equals(user.role())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only recruiters can manage vacancies");
        }

        return user.userId();
    }

    // Create vacancy
    @PostMapping
    public ResponseEntity<Vacancy> createVacancy(

            @CookieValue(
                    name = "IDENTITYSESSION",
                    required = false)
            String sessionCookie,

            @Valid @RequestBody
            VacancyManagementService.CreateVacancyRequest request) {

        Long recruiterId = getRecruiterId(
                sessionCookie == null
                        ? null
                        : "IDENTITYSESSION=" + sessionCookie);

        Vacancy vacancy =
                managementService.createVacancy(recruiterId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(vacancy);
    }

    // Update vacancy
    @PutMapping("/{vacancyId}")
    public ResponseEntity<Vacancy> updateVacancy(

            @CookieValue(
                    name = "IDENTITYSESSION",
                    required = false)
            String sessionCookie,

            @PathVariable Long vacancyId,

            @Valid @RequestBody
            VacancyManagementService.UpdateVacancyRequest request) {

        Long recruiterId = getRecruiterId(
                sessionCookie == null
                        ? null
                        : "IDENTITYSESSION=" + sessionCookie);

        return ResponseEntity.ok(
                managementService.updateVacancy(
                        recruiterId,
                        vacancyId,
                        request));
    }

    // Publish vacancy
    @PostMapping("/{vacancyId}/publish")
    public ResponseEntity<Vacancy> publishVacancy(

            @CookieValue(
                    name = "IDENTITYSESSION",
                    required = false)
            String sessionCookie,

            @PathVariable Long vacancyId) {

        Long recruiterId = getRecruiterId(
                sessionCookie == null
                        ? null
                        : "IDENTITYSESSION=" + sessionCookie);

        return ResponseEntity.ok(
                managementService.publishVacancy(
                        recruiterId,
                        vacancyId));
    }

    // Close vacancy
    @PostMapping("/{vacancyId}/close")
    public ResponseEntity<Vacancy> closeVacancy(

            @CookieValue(
                    name = "IDENTITYSESSION",
                    required = false)
            String sessionCookie,

            @PathVariable Long vacancyId) {

        Long recruiterId = getRecruiterId(
                sessionCookie == null
                        ? null
                        : "IDENTITYSESSION=" + sessionCookie);

        return ResponseEntity.ok(
                managementService.closeVacancy(
                        recruiterId,
                        vacancyId));
    }
}
