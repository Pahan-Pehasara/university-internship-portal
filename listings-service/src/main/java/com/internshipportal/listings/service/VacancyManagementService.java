
package com.internshipportal.listings.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.internshipportal.listings.exception.ResourceNotFoundException;
import com.internshipportal.listings.model.Vacancy;
import com.internshipportal.listings.model.VacancyStatus;
import com.internshipportal.listings.model.WorkMode;
import com.internshipportal.listings.repository.VacancyRepository;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Service
@Transactional
public class VacancyManagementService {

    private final VacancyRepository vacancyRepository;
    private final IdentityApprovalClient identityApprovalClient;

    public VacancyManagementService(
            VacancyRepository vacancyRepository,
            IdentityApprovalClient identityApprovalClient) {

        this.vacancyRepository = vacancyRepository;
        this.identityApprovalClient = identityApprovalClient;
    }

    @Transactional(readOnly = true)
    public List<Vacancy> listVacancies(Long recruiterId) {
        return vacancyRepository.findAllByOwnerIdOrderByIdDesc(recruiterId);
    }

    // Create a new vacancy
    public Vacancy createVacancy(
            Long recruiterId,
            CreateVacancyRequest request) {

        validateDeadline(request.applicationDeadline());

        Vacancy vacancy = new Vacancy();

        vacancy.setOwnerId(recruiterId);
        vacancy.setTitle(request.title());
        vacancy.setDescription(request.description());
        vacancy.setRequiredSkills(request.requiredSkills());
        vacancy.setLocation(request.location());
        vacancy.setWorkMode(request.workMode());
        vacancy.setApplicationDeadline(request.applicationDeadline());

        // New vacancies are created as DRAFT
        vacancy.setStatus(VacancyStatus.DRAFT);

        return vacancyRepository.save(vacancy);
    }

    // Update an existing vacancy
    public Vacancy updateVacancy(
            Long recruiterId,
            Long vacancyId,
            UpdateVacancyRequest request) {

        Vacancy vacancy = getOwnedVacancy(recruiterId, vacancyId);

        if (vacancy.getStatus() != VacancyStatus.DRAFT) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only draft vacancies can be edited");
        }

        validateDeadline(request.applicationDeadline());

        vacancy.setTitle(request.title());
        vacancy.setDescription(request.description());
        vacancy.setRequiredSkills(request.requiredSkills());
        vacancy.setLocation(request.location());
        vacancy.setWorkMode(request.workMode());
        vacancy.setApplicationDeadline(request.applicationDeadline());

        return vacancyRepository.save(vacancy);
    }

    // Publish a vacancy
    public Vacancy publishVacancy(
            Long recruiterId,
            Long vacancyId) {

        Vacancy vacancy = getOwnedVacancy(recruiterId, vacancyId);

        if (vacancy.getStatus() != VacancyStatus.DRAFT) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only draft vacancies can be published");
        }

        if (vacancy.getApplicationDeadline().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Application deadline must be in the future");
        }

        // Verify recruiter approval through Identity Service
        if (!identityApprovalClient.isRecruiterApproved(recruiterId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Recruiter approval is required before publishing");
        }

        vacancy.setStatus(VacancyStatus.PUBLISHED);

        return vacancyRepository.save(vacancy);
    }

    // Close a published vacancy
    public Vacancy closeVacancy(
            Long recruiterId,
            Long vacancyId) {

        Vacancy vacancy = getOwnedVacancy(recruiterId, vacancyId);

        if (vacancy.getStatus() != VacancyStatus.PUBLISHED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only published vacancies can be closed");
        }

        vacancy.setStatus(VacancyStatus.CLOSED);

        return vacancyRepository.save(vacancy);
    }

    // Find vacancy and verify ownership
    private Vacancy getOwnedVacancy(
            Long recruiterId,
            Long vacancyId) {

        return vacancyRepository.findByIdAndOwnerId(vacancyId, recruiterId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vacancy not found or you do not own this vacancy"));
    }

    // Validate application deadline
    private void validateDeadline(LocalDate deadline) {

        if (deadline == null || deadline.isBefore(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Application deadline must be today or a future date");
        }
    }

    // Request DTO for creating a vacancy
    public record CreateVacancyRequest(

            @NotBlank(message = "Title is required")
            @Size(max = 255, message = "Title cannot exceed 255 characters")
            String title,

            @Size(max = 2000, message = "Description cannot exceed 2000 characters")
            String description,

            @NotBlank(message = "Required skills are required")
            @Size(max = 255, message = "Required skills cannot exceed 255 characters")
            String requiredSkills,

            @NotBlank(message = "Location is required")
            @Size(max = 255, message = "Location cannot exceed 255 characters")
            String location,

            @NotNull(message = "Work mode is required")
            WorkMode workMode,

            @NotNull(message = "Application deadline is required")
            @FutureOrPresent(message = "Application deadline must be today or a future date")
            LocalDate applicationDeadline

    ) {}

    // Request DTO for updating a vacancy
    public record UpdateVacancyRequest(

            @NotBlank(message = "Title is required")
            @Size(max = 255, message = "Title cannot exceed 255 characters")
            String title,

            @Size(max = 2000, message = "Description cannot exceed 2000 characters")
            String description,

            @NotBlank(message = "Required skills are required")
            @Size(max = 255, message = "Required skills cannot exceed 255 characters")
            String requiredSkills,

            @NotBlank(message = "Location is required")
            @Size(max = 255, message = "Location cannot exceed 255 characters")
            String location,

            @NotNull(message = "Work mode is required")
            WorkMode workMode,

            @NotNull(message = "Application deadline is required")
            @FutureOrPresent(message = "Application deadline must be today or a future date")
            LocalDate applicationDeadline

    ) {}
}
