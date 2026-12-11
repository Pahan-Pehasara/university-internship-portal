package com.internshipportal.listings.controller;

import com.internshipportal.listings.dto.VacancyEligibilityResponse;
import com.internshipportal.listings.dto.VacancySummaryResponse;
import com.internshipportal.listings.model.WorkMode;
import com.internshipportal.listings.service.VacancySearchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vacancies")
public class VacancySearchController {

    private final VacancySearchService searchService;

    public VacancySearchController(VacancySearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping("/search")
    public ResponseEntity<List<VacancySummaryResponse>> searchVacancies(
            @RequestParam(required = false) String skill,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) WorkMode workMode) {
        return ResponseEntity.ok(searchService.searchOpenVacancies(skill, location, workMode));
    }

    @GetMapping("/{vacancyId}/eligibility")
    public ResponseEntity<VacancyEligibilityResponse> getVacancyEligibility(
            @PathVariable Long vacancyId) {
        return ResponseEntity.ok(searchService.checkEligibility(vacancyId));
    }
}
