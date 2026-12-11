package com.internshipportal.placementservice.controller;

import com.internshipportal.placementservice.client.IdentitySessionClient;
import com.internshipportal.placementservice.dto.ApplicantApplicationResponse;
import com.internshipportal.placementservice.dto.ApplicationReviewRequest;
import com.internshipportal.placementservice.dto.ApplicationStatusHistoryResponse;
import com.internshipportal.placementservice.service.RecruiterReviewService;
import com.internshipportal.placementservice.service.transition.RecruiterReviewActionType;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recruiter")
public class RecruiterReviewController {

    private final RecruiterReviewService reviewService;
    private final IdentitySessionClient identitySessionClient;

    public RecruiterReviewController(
            RecruiterReviewService reviewService,
            IdentitySessionClient identitySessionClient) {
        this.reviewService = reviewService;
        this.identitySessionClient = identitySessionClient;
    }

    @GetMapping("/vacancies/{vacancyId}/applications")
    public ResponseEntity<List<ApplicantApplicationResponse>> getApplicantsForVacancy(
            @CookieValue(name = "IDENTITYSESSION", required = false) String sessionCookie,
            @PathVariable Long vacancyId) {
        Long recruiterId = requireRecruiterId(sessionCookie);
        return ResponseEntity.ok(reviewService.getApplicantsForVacancy(recruiterId, vacancyId));
    }

    @PostMapping("/applications/{applicationId}/shortlist")
    public ResponseEntity<ApplicantApplicationResponse> shortlistApplication(
            @CookieValue(name = "IDENTITYSESSION", required = false) String sessionCookie,
            @PathVariable Long applicationId,
            @Valid @RequestBody(required = false) ApplicationReviewRequest request) {
        Long recruiterId = requireRecruiterId(sessionCookie);
        String note = request == null ? null : request.note();
        return ResponseEntity.ok(reviewService.reviewApplication(
                recruiterId, applicationId, RecruiterReviewActionType.SHORTLIST, note));
    }

    @PostMapping("/applications/{applicationId}/reject")
    public ResponseEntity<ApplicantApplicationResponse> rejectApplication(
            @CookieValue(name = "IDENTITYSESSION", required = false) String sessionCookie,
            @PathVariable Long applicationId,
            @Valid @RequestBody(required = false) ApplicationReviewRequest request) {
        Long recruiterId = requireRecruiterId(sessionCookie);
        String note = request == null ? null : request.note();
        return ResponseEntity.ok(reviewService.reviewApplication(
                recruiterId, applicationId, RecruiterReviewActionType.REJECT, note));
    }

    @PostMapping("/applications/{applicationId}/offer")
    public ResponseEntity<ApplicantApplicationResponse> offerApplication(
            @CookieValue(name = "IDENTITYSESSION", required = false) String sessionCookie,
            @PathVariable Long applicationId,
            @Valid @RequestBody(required = false) ApplicationReviewRequest request) {
        Long recruiterId = requireRecruiterId(sessionCookie);
        String note = request == null ? null : request.note();
        return ResponseEntity.ok(reviewService.reviewApplication(
                recruiterId, applicationId, RecruiterReviewActionType.OFFER, note));
    }

    @GetMapping("/applications/{applicationId}/history")
    public ResponseEntity<List<ApplicationStatusHistoryResponse>> getApplicationHistory(
            @CookieValue(name = "IDENTITYSESSION", required = false) String sessionCookie,
            @PathVariable Long applicationId) {
        Long recruiterId = requireRecruiterId(sessionCookie);
        return ResponseEntity.ok(reviewService.getApplicationHistory(recruiterId, applicationId));
    }

    private Long requireRecruiterId(String sessionCookie) {
        String cookieHeader = (sessionCookie == null || sessionCookie.isBlank())
                ? null
                : "IDENTITYSESSION=" + sessionCookie;
        return identitySessionClient.requireRecruiter(cookieHeader);
    }
}
