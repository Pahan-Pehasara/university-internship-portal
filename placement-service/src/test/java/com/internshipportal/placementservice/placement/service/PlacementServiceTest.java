package com.internshipportal.placementservice.placement.service;

import com.internshipportal.placementservice.placement.TestData;
import com.internshipportal.placementservice.placement.client.IdentityClient;
import com.internshipportal.placementservice.placement.exception.ForbiddenException;
import com.internshipportal.placementservice.placement.exception.InvalidStatusTransitionException;
import com.internshipportal.placementservice.placement.exception.NotFoundException;
import com.internshipportal.placementservice.model.ApplicationStatus;
import com.internshipportal.placementservice.placement.model.OfferDecision;
import com.internshipportal.placementservice.placement.model.Placement;
import com.internshipportal.placementservice.repository.ApplicationStatusHistoryRepository;
import com.internshipportal.placementservice.repository.InternshipApplicationRepository;
import com.internshipportal.placementservice.placement.repository.PlacementRepository;
import com.internshipportal.placementservice.model.InternshipApplication;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static com.internshipportal.placementservice.model.ApplicationStatus.ACCEPTED;
import static com.internshipportal.placementservice.model.ApplicationStatus.OFFERED;
import static com.internshipportal.placementservice.model.ApplicationStatus.SUBMITTED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlacementServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-10T10:00:00Z");

    private final Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);

    @Mock
    private InternshipApplicationRepository applications;
    @Mock
    private PlacementRepository placements;
    @Mock
    private IdentityClient identityClient;
    @Mock
    private ApplicationStatusHistoryRepository history;

    private PlacementService service;

    @BeforeEach
    void setUp() {
        service = new PlacementService(applications, placements, identityClient, history, clock);
    }

    private InternshipApplication app(long id, long studentId, ApplicationStatus status) {
        return TestData.application(id, studentId, status.name(), NOW.minus(Duration.ofDays(1)));
    }

    // ---------- student responds to an offer ----------

    @Test
    void studentAcceptsOwnOffer() {
        when(applications.findByIdForReview(1L)).thenReturn(Optional.of(app(1, 5, OFFERED)));
        when(applications.save(any())).thenAnswer(i -> i.getArgument(0));

        InternshipApplication result = service.respond(1L, 5L, OfferDecision.ACCEPT);

        assertEquals("ACCEPTED", result.getStatus());
        assertEquals(NOW, result.getStatusUpdatedAt());
    }

    @Test
    void studentDeclinesOwnOffer() {
        when(applications.findByIdForReview(1L)).thenReturn(Optional.of(app(1, 5, OFFERED)));
        when(applications.save(any())).thenAnswer(i -> i.getArgument(0));

        InternshipApplication result = service.respond(1L, 5L, OfferDecision.DECLINE);

        assertEquals("DECLINED", result.getStatus());
        assertEquals(NOW, result.getStatusUpdatedAt());
    }

    @Test
    void anotherStudentCannotRespond() {
        when(applications.findByIdForReview(1L)).thenReturn(Optional.of(app(1, 5, OFFERED)));

        assertThrows(ForbiddenException.class,
                () -> service.respond(1L, 99L, OfferDecision.ACCEPT));
        verify(applications, never()).save(any());
    }

    @Test
    void cannotRespondWhenNotOffered() {
        when(applications.findByIdForReview(1L)).thenReturn(Optional.of(app(1, 5, SUBMITTED)));

        assertThrows(InvalidStatusTransitionException.class,
                () -> service.respond(1L, 5L, OfferDecision.ACCEPT));
        verify(applications, never()).save(any());
    }

    // ---------- coordinator confirms ----------

    @Test
    void coordinatorConfirmsAcceptedOffer() {
        InternshipApplication accepted = app(1, 5, ACCEPTED);
        when(applications.findByIdForReview(1L)).thenReturn(Optional.of(accepted));
        when(applications.save(any())).thenAnswer(i -> i.getArgument(0));
        when(placements.save(any())).thenAnswer(i -> i.getArgument(0));

        Placement placement = service.confirm(1L, 9L);

        assertEquals("CONFIRMED", accepted.getStatus());
        assertEquals(NOW, accepted.getStatusUpdatedAt());
        assertEquals(5L, placement.getStudentId());
        assertEquals(9L, placement.getConfirmedBy());
        assertEquals(NOW, placement.getConfirmedAt());
    }

    @ParameterizedTest
    @EnumSource(value = ApplicationStatus.class, mode = EnumSource.Mode.EXCLUDE, names = "ACCEPTED")
    void cannotConfirmUnlessAccepted(ApplicationStatus status) {
        when(applications.findByIdForReview(1L)).thenReturn(Optional.of(app(1, 5, status)));

        assertThrows(InvalidStatusTransitionException.class, () -> service.confirm(1L, 9L));
        verify(placements, never()).save(any());
    }

    @Test
    void unknownApplicationIsNotFound() {
        when(applications.findByIdForReview(404L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.confirm(404L, 9L));
    }

    // ---------- coordinator lists ----------

    @Test
    void acceptedOffersAreListed() {
        List<InternshipApplication> accepted = List.of(app(1, 5, ACCEPTED), app(2, 6, ACCEPTED));
        when(applications.findByStatus("ACCEPTED")).thenReturn(accepted);

        assertEquals(2, service.acceptedOffers().size());
    }
}
