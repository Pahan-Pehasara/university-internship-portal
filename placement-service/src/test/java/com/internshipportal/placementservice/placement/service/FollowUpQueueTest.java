package com.internshipportal.placementservice.placement.service;

import com.internshipportal.placementservice.placement.TestData;
import com.internshipportal.placementservice.placement.client.IdentityClient;
import com.internshipportal.placementservice.placement.dto.FollowUpItem;
import com.internshipportal.placementservice.placement.dto.StudentSummary;
import com.internshipportal.placementservice.placement.exception.ServiceUnavailableException;
import com.internshipportal.placementservice.model.ApplicationStatus;
import com.internshipportal.placementservice.placement.model.FollowUpReason;
import com.internshipportal.placementservice.repository.ApplicationStatusHistoryRepository;
import com.internshipportal.placementservice.repository.InternshipApplicationRepository;
import com.internshipportal.placementservice.placement.repository.PlacementRepository;
import com.internshipportal.placementservice.model.InternshipApplication;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;

import static com.internshipportal.placementservice.model.ApplicationStatus.SUBMITTED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FollowUpQueueTest {

    private static final String COOKIE = "test-cookie";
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

    private InternshipApplication app(long id, long studentId, ApplicationStatus status, Duration age) {
        return TestData.application(id, studentId, status.name(), NOW.minus(age));
    }

    private void givenCohort(Long... ids) {
        List<StudentSummary> students = Arrays.stream(ids)
                .map(i -> new StudentSummary(i, "Student " + i, "s" + i + "@uni.test"))
                .toList();
        when(identityClient.getStudents(COOKIE)).thenReturn(students);
    }

    private void givenApplications(InternshipApplication... list) {
        when(applications.findByStudentIdIn(any())).thenReturn(List.of(list));
    }

    // ---------- reason 1: never applied ----------

    @Test
    void studentWithNoApplicationsIsFlaggedNeverApplied() {
        givenCohort(1L);
        givenApplications();

        List<FollowUpItem> queue = service.followUp(COOKIE);

        assertEquals(1, queue.size());
        assertEquals(1L, queue.get(0).studentId());
        assertEquals(FollowUpReason.NEVER_APPLIED, queue.get(0).reason());
        assertNull(queue.get(0).daysUnchanged());
    }

    // ---------- reason 2: unchanged for 7 days ----------

    @ParameterizedTest
    @EnumSource(value = ApplicationStatus.class, names = {"SUBMITTED", "SHORTLISTED"})
    void staleSubmittedOrShortlistedIsFlagged(ApplicationStatus status) {
        givenCohort(1L);
        givenApplications(app(1, 1, status, Duration.ofDays(10)));

        List<FollowUpItem> queue = service.followUp(COOKIE);

        assertEquals(1, queue.size());
        assertEquals(FollowUpReason.STATUS_UNCHANGED_7_DAYS, queue.get(0).reason());
        assertEquals(10L, queue.get(0).daysUnchanged());
    }

    // ---------- the seven-day boundary ----------

    @ParameterizedTest
    @CsvSource({"PT167H59M,false", "PT168H,true", "P8D,true"}) // 6d 23h 59m, exactly 7d, 8d
    void sevenDayBoundary(String age, boolean expectedFlagged) {
        givenCohort(1L);
        givenApplications(app(1, 1, SUBMITTED, Duration.parse(age)));

        assertEquals(expectedFlagged, !service.followUp(COOKIE).isEmpty());
    }

    @Test
    void recentApplicationIsNotFlagged() {
        givenCohort(1L);
        givenApplications(app(1, 1, SUBMITTED, Duration.ofDays(3)));

        assertTrue(service.followUp(COOKIE).isEmpty());
    }

    // ---------- exclusions ----------

    @ParameterizedTest
    @EnumSource(value = ApplicationStatus.class, names = {"OFFERED", "ACCEPTED", "CONFIRMED"})
    void studentWithOpenAcceptedOrConfirmedIsExcluded(ApplicationStatus blocking) {
        givenCohort(1L);
        givenApplications(
                app(1, 1, SUBMITTED, Duration.ofDays(20)), // stale, but...
                app(2, 1, blocking, Duration.ofDays(1)));  // ...they hold an offer

        assertTrue(service.followUp(COOKIE).isEmpty());
    }

    @ParameterizedTest
    @EnumSource(value = ApplicationStatus.class, names = {"REJECTED", "DECLINED"})
    void rejectedOrDeclinedOnlyIsNotFlagged(ApplicationStatus status) {
        givenCohort(1L);
        givenApplications(app(1, 1, status, Duration.ofDays(30)));

        assertTrue(service.followUp(COOKIE).isEmpty());
    }

    // ---------- other behaviour ----------

    @Test
    void oldestStaleApplicationIsReported() {
        givenCohort(1L);
        givenApplications(
                app(1, 1, SUBMITTED, Duration.ofDays(10)),
                app(2, 1, SUBMITTED, Duration.ofDays(20)));

        List<FollowUpItem> queue = service.followUp(COOKIE);

        assertEquals(1, queue.size());
        assertEquals(20L, queue.get(0).daysUnchanged());
    }

    @Test
    void mixedCohortReturnsOnlyTheFlaggedStudents() {
        givenCohort(1L, 2L, 3L, 4L);
        givenApplications(
                app(1, 2, SUBMITTED, Duration.ofDays(10)),                       // stale
                app(2, 3, ApplicationStatus.OFFERED, Duration.ofDays(9)),        // excluded
                app(3, 4, ApplicationStatus.SHORTLISTED, Duration.ofDays(3)));   // too recent

        List<FollowUpItem> queue = service.followUp(COOKIE);

        assertEquals(2, queue.size());
        assertEquals(1L, queue.get(0).studentId());
        assertEquals(FollowUpReason.NEVER_APPLIED, queue.get(0).reason());
        assertEquals(2L, queue.get(1).studentId());
        assertEquals(FollowUpReason.STATUS_UNCHANGED_7_DAYS, queue.get(1).reason());
    }

    @Test
    void emptyCohortReturnsEmptyQueue() {
        when(identityClient.getStudents(COOKIE)).thenReturn(List.of());

        assertTrue(service.followUp(COOKIE).isEmpty());
        verifyNoInteractions(applications);
    }

    @Test
    void identityDownIsReportedAsServiceUnavailable() {
        when(identityClient.getStudents(COOKIE))
                .thenThrow(new ServiceUnavailableException("Identity service is unavailable"));

        assertThrows(ServiceUnavailableException.class, () -> service.followUp(COOKIE));
        verifyNoInteractions(applications);
    }
}
