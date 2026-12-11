package com.internshipportal.placementservice.service;

import com.internshipportal.placementservice.client.ListingsVacancyClient;
import com.internshipportal.placementservice.dto.ApplicantApplicationResponse;
import com.internshipportal.placementservice.dto.ApplicationStatusHistoryResponse;
import com.internshipportal.placementservice.exception.ForbiddenException;
import com.internshipportal.placementservice.exception.ResourceNotFoundException;
import com.internshipportal.placementservice.model.ApplicationStatus;
import com.internshipportal.placementservice.model.ApplicationStatusHistory;
import com.internshipportal.placementservice.model.InternshipApplication;
import com.internshipportal.placementservice.repository.ApplicationStatusHistoryRepository;
import com.internshipportal.placementservice.repository.InternshipApplicationRepository;
import com.internshipportal.placementservice.service.transition.RecruiterReviewAction;
import com.internshipportal.placementservice.service.transition.RecruiterReviewActionType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Handles recruiter application review, vacancy ownership verification,
 * status transitions, and audit history recording.
 */
@Service
public class RecruiterReviewService {

    private final InternshipApplicationRepository applicationRepository;
    private final ApplicationStatusHistoryRepository historyRepository;
    private final ListingsVacancyClient listingsVacancyClient;
    private final Map<RecruiterReviewActionType, RecruiterReviewAction> reviewActions;

    public RecruiterReviewService(
            InternshipApplicationRepository applicationRepository,
            ApplicationStatusHistoryRepository historyRepository,
            ListingsVacancyClient listingsVacancyClient,
            List<RecruiterReviewAction> actions) {
        this.applicationRepository = applicationRepository;
        this.historyRepository = historyRepository;
        this.listingsVacancyClient = listingsVacancyClient;
        this.reviewActions = new EnumMap<>(RecruiterReviewActionType.class);
        for (RecruiterReviewAction action : actions) {
            this.reviewActions.put(action.actionType(), action);
        }
    }

    @Transactional(readOnly = true)
    public List<ApplicantApplicationResponse> getApplicantsForVacancy(Long recruiterId, Long vacancyId) {
        verifyVacancyOwnership(recruiterId, vacancyId);
        return applicationRepository.findByVacancyIdOrderByCreatedAtDesc(vacancyId).stream()
                .map(ApplicantApplicationResponse::from)
                .toList();
    }

    @Transactional
    public ApplicantApplicationResponse reviewApplication(
            Long recruiterId,
            Long applicationId,
            RecruiterReviewActionType actionType,
            String note) {
        Long vacancyId = applicationRepository.findVacancyIdByApplicationId(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found: " + applicationId));
        verifyVacancyOwnership(recruiterId, vacancyId);
        InternshipApplication application = applicationRepository.findByIdForReview(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found: " + applicationId));

        RecruiterReviewAction action = reviewActions.get(actionType);
        if (action == null) {
            throw new IllegalArgumentException("Unsupported review action: " + actionType);
        }

        ApplicationStatus previousStatus = application.getStatusEnum();
        action.validate(previousStatus);

        String sanitizedNote = (note == null || note.isBlank()) ? null : note.trim();
        ApplicationStatus nextStatus = action.targetStatus();
        application.applyStatusTransition(nextStatus, sanitizedNote);
        InternshipApplication saved = applicationRepository.save(application);

        ApplicationStatusHistory history = new ApplicationStatusHistory(
                saved.getId(),
                previousStatus,
                nextStatus,
                recruiterId,
                sanitizedNote);
        historyRepository.save(history);

        return ApplicantApplicationResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<ApplicationStatusHistoryResponse> getApplicationHistory(Long recruiterId, Long applicationId) {
        InternshipApplication application = findApplication(applicationId);
        verifyVacancyOwnership(recruiterId, application.getVacancyId());

        return historyRepository.findByApplicationIdOrderByCreatedAtAsc(applicationId).stream()
                .map(ApplicationStatusHistoryResponse::from)
                .toList();
    }

    private InternshipApplication findApplication(Long applicationId) {
        return applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Application not found: " + applicationId));
    }

    private void verifyVacancyOwnership(Long recruiterId, Long vacancyId) {
        ListingsVacancyClient.VacancyDetails vacancy = listingsVacancyClient.getVacancyDetails(vacancyId);
        if (!recruiterId.equals(vacancy.ownerId())) {
            throw new ForbiddenException(
                    "Recruiter " + recruiterId + " does not own vacancy " + vacancyId);
        }
    }
}
