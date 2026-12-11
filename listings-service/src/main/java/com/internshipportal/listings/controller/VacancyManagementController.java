
package com.internshipportal.listings.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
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
    private Long getRecruiterId(String sessionId) {

        IdentitySessionClient.AuthenticatedUser user =
                identitySessionClient.getCurrentUser(
                        sessionId == null ? null : "IDENTITYSESSION=" + sessionId);

        if (!"RECRUITER".equals(user.role())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only recruiters can manage vacancies");
        }

        return user.userId();
    }

    @GetMapping("/me")
    public List<Vacancy> listVacancies(
            @CookieValue(name = "IDENTITYSESSION", required = false) String sessionId) {
        return managementService.listVacancies(getRecruiterId(sessionId));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<VacancyValidationError> handleValidation(MethodArgumentNotValidException error) {
        Map<String, String> fields = new LinkedHashMap<>();
        error.getBindingResult().getFieldErrors()
                .forEach(field -> fields.putIfAbsent(field.getField(), field.getDefaultMessage()));
        return ResponseEntity.badRequest().body(new VacancyValidationError("Check the highlighted fields", fields));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handleActionError(ResponseStatusException error) {
        return ResponseEntity.status(error.getStatusCode())
                .body(Map.of("message", error.getReason() == null ? "Vacancy request failed" : error.getReason()));
    }

    public record VacancyValidationError(String message, Map<String, String> fieldErrors) {}

    // Create vacancy
    @PostMapping
    public ResponseEntity<Vacancy> createVacancy(

            @CookieValue(
                    name = "IDENTITYSESSION",
                    required = false)
            String sessionCookie,

            @Valid @RequestBody
            VacancyManagementService.CreateVacancyRequest request) {

        Long recruiterId = getRecruiterId(sessionCookie);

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

        Long recruiterId = getRecruiterId(sessionCookie);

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

        Long recruiterId = getRecruiterId(sessionCookie);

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

        Long recruiterId = getRecruiterId(sessionCookie);

        return ResponseEntity.ok(
                managementService.closeVacancy(
                        recruiterId,
                        vacancyId));
    }
}
