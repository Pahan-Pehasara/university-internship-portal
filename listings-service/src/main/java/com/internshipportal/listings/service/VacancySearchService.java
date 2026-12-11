package com.internshipportal.listings.service;

import com.internshipportal.listings.dto.VacancyEligibilityResponse;
import com.internshipportal.listings.dto.VacancySummaryResponse;
import com.internshipportal.listings.exception.ResourceNotFoundException;
import com.internshipportal.listings.model.Vacancy;
import com.internshipportal.listings.model.VacancyStatus;
import com.internshipportal.listings.model.WorkMode;
import com.internshipportal.listings.repository.VacancyRepository;
import com.internshipportal.listings.service.filter.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class VacancySearchService {

    private final VacancyRepository vacancyRepository;

    public VacancySearchService(VacancyRepository vacancyRepository) {
        this.vacancyRepository = vacancyRepository;
    }

    public List<VacancySummaryResponse> searchOpenVacancies(String skill, String location, WorkMode workMode) {
        LocalDate today = LocalDate.now();

        Specification<Vacancy> spec = (root, query, cb) -> cb.and(
                cb.equal(root.get("status"), VacancyStatus.PUBLISHED),
                cb.greaterThanOrEqualTo(root.get("applicationDeadline"), today)
        );

        List<VacancyFilterStrategy> strategies = List.of(
                new SkillFilterStrategy(skill),
                new LocationFilterStrategy(location),
                new WorkModeFilterStrategy(workMode)
        );

        for (VacancyFilterStrategy strategy : strategies) {
            spec = spec.and(strategy.toSpecification());
        }

        return vacancyRepository.findAll(spec)
                .stream()
                .map(VacancySummaryResponse::fromEntity)
                .toList();
    }

    public VacancyEligibilityResponse checkEligibility(Long vacancyId) {
        Vacancy vacancy = vacancyRepository.findById(vacancyId)
                .orElseThrow(() -> new ResourceNotFoundException("Vacancy not found with ID: " + vacancyId));

        LocalDate today = LocalDate.now();
        if (vacancy.getStatus() != VacancyStatus.PUBLISHED) {
            return new VacancyEligibilityResponse(
                    vacancy.getId(),
                    vacancy.getOwnerId(),
                    vacancy.getStatus(),
                    vacancy.getApplicationDeadline(),
                    false,
                    "Vacancy is not open (current status: " + vacancy.getStatus() + ")"
            );
        }

        if (vacancy.getApplicationDeadline().isBefore(today)) {
            return new VacancyEligibilityResponse(
                    vacancy.getId(),
                    vacancy.getOwnerId(),
                    vacancy.getStatus(),
                    vacancy.getApplicationDeadline(),
                    false,
                    "Application deadline (" + vacancy.getApplicationDeadline() + ") has passed"
            );
        }

        return new VacancyEligibilityResponse(
                vacancy.getId(),
                vacancy.getOwnerId(),
                vacancy.getStatus(),
                vacancy.getApplicationDeadline(),
                true,
                "Vacancy is open and eligible for applications"
        );
    }
}
