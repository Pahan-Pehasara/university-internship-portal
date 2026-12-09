package com.internshipportal.placementservice.service;

import com.internshipportal.placementservice.client.ListingsEligibilityClient;
import com.internshipportal.placementservice.dto.ApplicationResponse;
import com.internshipportal.placementservice.dto.CreateApplicationRequest;
import com.internshipportal.placementservice.exception.DuplicateApplicationException;
import com.internshipportal.placementservice.exception.IneligibleVacancyException;
import com.internshipportal.placementservice.model.InternshipApplication;
import com.internshipportal.placementservice.repository.InternshipApplicationRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ApplicationSubmissionService {

    private final InternshipApplicationRepository repository;
    private final ListingsEligibilityClient eligibilityClient;

    public ApplicationSubmissionService(
            InternshipApplicationRepository repository,
            ListingsEligibilityClient eligibilityClient) {
        this.repository = repository;
        this.eligibilityClient = eligibilityClient;
    }

    @Transactional
    public ApplicationResponse submitApplication(String studentId, CreateApplicationRequest request) {
        if (!eligibilityClient.isVacancyEligible(request.vacancyId())) {
            throw new IneligibleVacancyException("Vacancy " + request.vacancyId() + " is closed, expired, or ineligible");
        }

        if (repository.existsByStudentIdAndVacancyId(studentId, request.vacancyId())) {
            throw new DuplicateApplicationException("Student has already applied to vacancy " + request.vacancyId());
        }

        InternshipApplication entity = new InternshipApplication();
        entity.setStudentId(studentId);
        entity.setVacancyId(request.vacancyId());
        entity.setStatus("SUBMITTED");

        try {
            InternshipApplication saved = repository.saveAndFlush(entity);
            return toResponse(saved);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateApplicationException("Duplicate application for vacancy " + request.vacancyId());
        }
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> getApplicationsForStudent(String studentId) {
        return repository.findByStudentIdOrderByCreatedAtDesc(studentId)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    private ApplicationResponse toResponse(InternshipApplication app) {
        return new ApplicationResponse(
            app.getId(),
            app.getStudentId(),
            app.getVacancyId(),
            app.getStatus(),
            app.getCreatedAt()
        );
    }
}