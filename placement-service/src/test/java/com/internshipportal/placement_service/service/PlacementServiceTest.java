package com.internshipportal.placement_service.service;

import com.internshipportal.placement_service.client.IdentityClient;
import com.internshipportal.placement_service.exception.ForbiddenException;
import com.internshipportal.placement_service.exception.InvalidStatusTransitionException;
import com.internshipportal.placement_service.exception.NotFoundException;
import com.internshipportal.placement_service.model.Application;
import com.internshipportal.placement_service.model.ApplicationStatus;
import com.internshipportal.placement_service.model.OfferDecision;
import com.internshipportal.placement_service.model.Placement;
import com.internshipportal.placement_service.repository.ApplicationRepository;
import com.internshipportal.placement_service.repository.PlacementRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static com.internshipportal.placement_service.model.ApplicationStatus.ACCEPTED;
import static com.internshipportal.placement_service.model.ApplicationStatus.CONFIRMED;
import static com.internshipportal.placement_service.model.ApplicationStatus.DECLINED;
import static com.internshipportal.placement_service.model.ApplicationStatus.OFFERED;
import static com.internshipportal.placement_service.model.ApplicationStatus.SUBMITTED;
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
    private ApplicationRepository applications;
    @Mock
    private PlacementRepository placements;
    @Mock
    private IdentityClient identityClient;

    private PlacementService service;

    @BeforeEach
    void setUp() {
        service = new PlacementService(applications, placements, identityClient, clock);
    }

    private Application app(long id, long studentId, ApplicationStatus status) {
        Application application = new Application(studentId, 100 + id, status,
                NOW.minus(Duration.ofDays(1)));
        ReflectionTestUtils.setField(application, "id", id);
        return application;
    }

    // ---------- student responds to an offer ----------

    @Test
    void studentAcceptsOwnOffer() {
        when(applications.findById(1L)).thenReturn(Optional.of(app(1, 5, OFFERED)));
        when(applications.save(any())).thenAnswer(i -> i.getArgument(0));

        Application result = service.respond(1L, 5L, OfferDecision.ACCEPT);

        assertEquals(ACCEPTED, result.getStatus());
        assertEquals(NOW, result.getStatusUpdatedAt());
    }

    @Test
    void studentDeclinesOwnOffer() {
        when(applications.findById(1L)).thenReturn(Optional.of(app(1, 5, OFFERED)));
        when(applications.save(any())).thenAnswer(i -> i.getArgument(0));

        Application result = service.respond(1L, 5L, OfferDecision.DECLINE);

        assertEquals(DECLINED, result.getStatus());
        assertEquals(NOW, result.getStatusUpdatedAt());
    }

    @Test
    void anotherStudentCannotRespond() {
        when(applications.findById(1L)).thenReturn(Optional.of(app(1, 5, OFFERED)));

        assertThrows(ForbiddenException.class,
                () -> service.respond(1L, 99L, OfferDecision.ACCEPT));
        verify(applications, never()).save(any());
    }

    @Test
    void cannotRespondWhenNotOffered() {
        when(applications.findById(1L)).thenReturn(Optional.of(app(1, 5, SUBMITTED)));

        assertThrows(InvalidStatusTransitionException.class,
                () -> service.respond(1L, 5L, OfferDecision.ACCEPT));
        verify(applications, never()).save(any());
    }

    // ---------- coordinator confirms ----------

    @Test
    void coordinatorConfirmsAcceptedOffer() {
        Application accepted = app(1, 5, ACCEPTED);
        when(applications.findById(1L)).thenReturn(Optional.of(accepted));
        when(applications.save(any())).thenAnswer(i -> i.getArgument(0));
        when(placements.save(any())).thenAnswer(i -> i.getArgument(0));

        Placement placement = service.confirm(1L, 9L);

        assertEquals(CONFIRMED, accepted.getStatus());
        assertEquals(NOW, accepted.getStatusUpdatedAt());
        assertEquals(5L, placement.getStudentId());
        assertEquals(9L, placement.getConfirmedBy());
        assertEquals(NOW, placement.getConfirmedAt());
    }

    @ParameterizedTest
    @EnumSource(value = ApplicationStatus.class, mode = EnumSource.Mode.EXCLUDE, names = "ACCEPTED")
    void cannotConfirmUnlessAccepted(ApplicationStatus status) {
        when(applications.findById(1L)).thenReturn(Optional.of(app(1, 5, status)));

        assertThrows(InvalidStatusTransitionException.class, () -> service.confirm(1L, 9L));
        verify(placements, never()).save(any());
    }

    @Test
    void unknownApplicationIsNotFound() {
        when(applications.findById(404L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.confirm(404L, 9L));
    }

    // ---------- coordinator lists ----------

    @Test
    void acceptedOffersAreListed() {
        List<Application> accepted = List.of(app(1, 5, ACCEPTED), app(2, 6, ACCEPTED));
        when(applications.findByStatus(ACCEPTED)).thenReturn(accepted);

        assertEquals(2, service.acceptedOffers().size());
    }
}