package com.internshipportal.placementservice.service;

import com.internshipportal.placementservice.client.ListingsVacancyClient;
import com.internshipportal.placementservice.dto.ApplicantApplicationResponse;
import com.internshipportal.placementservice.exception.ForbiddenException;
import com.internshipportal.placementservice.exception.InvalidStatusTransitionException;
import com.internshipportal.placementservice.model.ApplicationStatus;
import com.internshipportal.placementservice.model.ApplicationStatusHistory;
import com.internshipportal.placementservice.model.InternshipApplication;
import com.internshipportal.placementservice.repository.ApplicationStatusHistoryRepository;
import com.internshipportal.placementservice.repository.InternshipApplicationRepository;
import com.internshipportal.placementservice.service.transition.OfferReviewAction;
import com.internshipportal.placementservice.service.transition.RecruiterReviewActionType;
import com.internshipportal.placementservice.service.transition.RejectReviewAction;
import com.internshipportal.placementservice.service.transition.ShortlistReviewAction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecruiterReviewServiceTest {

    @Mock
    private InternshipApplicationRepository applicationRepository;

    @Mock
    private ApplicationStatusHistoryRepository historyRepository;

    @Mock
    private ListingsVacancyClient listingsVacancyClient;

    private RecruiterReviewService reviewService;

    @BeforeEach
    void setUp() {
        reviewService = new RecruiterReviewService(
                applicationRepository,
                historyRepository,
                listingsVacancyClient,
                List.of(new ShortlistReviewAction(), new RejectReviewAction(), new OfferReviewAction())
        );
    }

    @Test
    void shortlistAndOfferValidTransitionsRecordHistory() {
        InternshipApplication app = new InternshipApplication("10", 100L);
        when(applicationRepository.findVacancyIdByApplicationId(1L)).thenReturn(Optional.of(100L));
        when(applicationRepository.findByIdForReview(1L)).thenReturn(Optional.of(app));
        when(listingsVacancyClient.getVacancyDetails(100L)).thenReturn(
                new ListingsVacancyClient.VacancyDetails(100L, 2L, "PUBLISHED", LocalDate.now().plusDays(10), true, null));
        when(applicationRepository.save(any(InternshipApplication.class))).thenAnswer(inv -> inv.getArgument(0));

        ApplicantApplicationResponse shortlisted = reviewService.reviewApplication(
                2L, 1L, RecruiterReviewActionType.SHORTLIST, "Strong Java skills");
        assertThat(shortlisted.status()).isEqualTo(ApplicationStatus.SHORTLISTED);
        assertThat(shortlisted.recruiterNote()).isEqualTo("Strong Java skills");

        ApplicantApplicationResponse offered = reviewService.reviewApplication(
                2L, 1L, RecruiterReviewActionType.OFFER, "Welcome aboard");
        assertThat(offered.status()).isEqualTo(ApplicationStatus.OFFERED);
        assertThat(offered.recruiterNote()).isEqualTo("Welcome aboard");

        verify(historyRepository, org.mockito.Mockito.times(2)).save(any(ApplicationStatusHistory.class));
    }

    @Test
    void rejectActionFromDifferentRecruiterThrowsForbidden() {
        when(applicationRepository.findVacancyIdByApplicationId(1L)).thenReturn(Optional.of(100L));
        when(listingsVacancyClient.getVacancyDetails(100L)).thenReturn(
                new ListingsVacancyClient.VacancyDetails(100L, 2L, "PUBLISHED", LocalDate.now().plusDays(10), true, null));

        assertThatThrownBy(() -> reviewService.reviewApplication(
                99L, 1L, RecruiterReviewActionType.REJECT, "Not owner"))
                .isInstanceOf(ForbiddenException.class);

        verify(applicationRepository, never()).save(any());
        verify(historyRepository, never()).save(any());
    }

    @Test
    void offerDirectlyFromSubmittedThrowsInvalidStatusTransition() {
        InternshipApplication app = new InternshipApplication("10", 100L);
        when(applicationRepository.findVacancyIdByApplicationId(1L)).thenReturn(Optional.of(100L));
        when(applicationRepository.findByIdForReview(1L)).thenReturn(Optional.of(app));
        when(listingsVacancyClient.getVacancyDetails(100L)).thenReturn(
                new ListingsVacancyClient.VacancyDetails(100L, 2L, "PUBLISHED", LocalDate.now().plusDays(10), true, null));

        assertThatThrownBy(() -> reviewService.reviewApplication(
                2L, 1L, RecruiterReviewActionType.OFFER, "Skip shortlist"))
                .isInstanceOf(InvalidStatusTransitionException.class)
                .hasMessageContaining("OFFER");

        verify(applicationRepository, never()).save(any());
    }
}
