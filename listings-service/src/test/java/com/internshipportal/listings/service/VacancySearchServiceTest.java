package com.internshipportal.listings.service;

import com.internshipportal.listings.dto.VacancyEligibilityResponse;
import com.internshipportal.listings.model.Vacancy;
import com.internshipportal.listings.model.VacancyStatus;
import com.internshipportal.listings.repository.VacancyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VacancySearchServiceTest {

    @Mock
    private VacancyRepository vacancyRepository;

    @InjectMocks
    private VacancySearchService service;

    @Test
    void shouldReturnEligibleForPublishedFutureVacancy() {
        Vacancy v = new Vacancy();
        v.setOwnerId(10L);
        v.setStatus(VacancyStatus.PUBLISHED);
        v.setApplicationDeadline(LocalDate.now().plusDays(5));
        when(vacancyRepository.findById(1L)).thenReturn(Optional.of(v));

        VacancyEligibilityResponse res = service.checkEligibility(1L);
        assertTrue(res.eligible());
    }

    @Test
    void shouldReturnIneligibleForClosedVacancy() {
        Vacancy v = new Vacancy();
        v.setOwnerId(10L);
        v.setStatus(VacancyStatus.CLOSED);
        v.setApplicationDeadline(LocalDate.now().plusDays(5));
        when(vacancyRepository.findById(2L)).thenReturn(Optional.of(v));

        VacancyEligibilityResponse res = service.checkEligibility(2L);
        assertFalse(res.eligible());
    }

    @Test
    void shouldReturnIneligibleForExpiredVacancy() {
        Vacancy v = new Vacancy();
        v.setOwnerId(10L);
        v.setStatus(VacancyStatus.PUBLISHED);
        v.setApplicationDeadline(LocalDate.now().minusDays(1));
        when(vacancyRepository.findById(3L)).thenReturn(Optional.of(v));

        VacancyEligibilityResponse res = service.checkEligibility(3L);
        assertFalse(res.eligible());
    }
}
