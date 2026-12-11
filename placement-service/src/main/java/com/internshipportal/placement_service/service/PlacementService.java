package com.internshipportal.placement_service.service;

import com.internshipportal.placement_service.client.IdentityClient;
import com.internshipportal.placement_service.dto.FollowUpItem;
import com.internshipportal.placement_service.dto.StudentSummary;
import com.internshipportal.placement_service.exception.ForbiddenException;
import com.internshipportal.placement_service.exception.InvalidStatusTransitionException;
import com.internshipportal.placement_service.exception.NotFoundException;
import com.internshipportal.placement_service.model.ApplicationStatus;
import com.internshipportal.placement_service.model.FollowUpReason;
import com.internshipportal.placement_service.model.OfferDecision;
import com.internshipportal.placement_service.model.Placement;
import com.internshipportal.placement_service.repository.ApplicationRepository;
import com.internshipportal.placement_service.repository.PlacementRepository;
import com.internshipportal.placementservice.model.InternshipApplication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static com.internshipportal.placement_service.model.ApplicationStatus.ACCEPTED;
import static com.internshipportal.placement_service.model.ApplicationStatus.CONFIRMED;
import static com.internshipportal.placement_service.model.ApplicationStatus.DECLINED;
import static com.internshipportal.placement_service.model.ApplicationStatus.OFFERED;
import static com.internshipportal.placement_service.model.ApplicationStatus.SHORTLISTED;
import static com.internshipportal.placement_service.model.ApplicationStatus.SUBMITTED;

@Service
public class PlacementService {

    // A student holding any of these is already being looked after, so they are excluded.
    private static final Set<ApplicationStatus> EXCLUDING_STATUSES =
            EnumSet.of(OFFERED, ACCEPTED, CONFIRMED);

    // Only these statuses can make a student "stale".
    private static final Set<ApplicationStatus> STALE_CANDIDATE_STATUSES =
            EnumSet.of(SUBMITTED, SHORTLISTED);

    private static final Duration STALE_AFTER = Duration.ofDays(7);

    private final ApplicationRepository applications;
    private final PlacementRepository placements;
    private final IdentityClient identityClient;
    private final Clock clock;

    public PlacementService(ApplicationRepository applications,
                            PlacementRepository placements,
                            IdentityClient identityClient,
                            Clock clock) {
        this.applications = applications;
        this.placements = placements;
        this.identityClient = identityClient;
        this.clock = clock;
    }

    /** A student accepts or declines their own offer. */
    @Transactional
    public InternshipApplication respond(Long applicationId, Long studentId, OfferDecision decision) {
        InternshipApplication application = find(applicationId);

        // Ownership is checked first so one student cannot probe another's offers.
        if (!String.valueOf(studentId).equals(application.getStudentId())) {
            throw new ForbiddenException("You can only respond to your own offer");
        }
        if (statusOf(application) != OFFERED) {
            throw new InvalidStatusTransitionException("Only an OFFERED application can be answered");
        }

        ApplicationStatus newStatus = decision == OfferDecision.ACCEPT ? ACCEPTED : DECLINED;
        application.setStatus(newStatus.name());
        application.setStatusUpdatedAt(clock.instant());
        return applications.save(application);
    }

    /** A coordinator confirms an accepted offer and records the placement. */
    @Transactional
    public Placement confirm(Long applicationId, Long coordinatorId) {
        InternshipApplication application = find(applicationId);

        if (statusOf(application) != ACCEPTED) {
            throw new InvalidStatusTransitionException("Only an ACCEPTED offer can be confirmed");
        }

        Instant now = clock.instant();
        application.setStatus(CONFIRMED.name());
        application.setStatusUpdatedAt(now);
        applications.save(application);

        return placements.save(new Placement(application.getId(),
                numericId(application.getStudentId()), application.getVacancyId(),
                coordinatorId, now));
    }

    @Transactional(readOnly = true)
    public List<InternshipApplication> acceptedOffers() {
        return applications.findByStatus(ACCEPTED.name());
    }

    @Transactional(readOnly = true)
    public List<Placement> confirmedPlacements() {
        return placements.findAll();
    }

    /**
     * Builds the coordinator follow-up queue for the whole student cohort.
     * The cohort comes from Identity, using the coordinator's own session cookie.
     */
    @Transactional(readOnly = true)
    public List<FollowUpItem> followUp(String sessionCookie) {
        List<StudentSummary> cohort = identityClient.getStudents(sessionCookie);
        if (cohort.isEmpty()) {
            return List.of();
        }

        Instant now = clock.instant();
        // An application is stale when its last status change is at or before this instant,
        // so exactly 7 days counts ("at least seven days").
        Instant cutoff = now.minus(STALE_AFTER);

        List<String> studentIds = cohort.stream().map(s -> String.valueOf(s.id())).toList();
        Map<String, List<InternshipApplication>> byStudent = applications
                .findByStudentIdIn(studentIds)
                .stream()
                .collect(Collectors.groupingBy(InternshipApplication::getStudentId));

        List<FollowUpItem> queue = new ArrayList<>();
        for (StudentSummary student : cohort) {
            List<InternshipApplication> studentApplications =
                    byStudent.getOrDefault(String.valueOf(student.id()), List.of());

            if (studentApplications.isEmpty()) {
                queue.add(new FollowUpItem(student.id(), student.fullName(),
                        FollowUpReason.NEVER_APPLIED, null));
                continue;
            }

            boolean excluded = studentApplications.stream()
                    .anyMatch(a -> EXCLUDING_STATUSES.contains(statusOf(a)));
            if (excluded) {
                continue;
            }

            // If several applications are stale, report the oldest one.
            studentApplications.stream()
                    .filter(a -> STALE_CANDIDATE_STATUSES.contains(statusOf(a)))
                    .filter(a -> !lastChange(a).isAfter(cutoff))
                    .min(Comparator.comparing(PlacementService::lastChange))
                    .ifPresent(stale -> queue.add(new FollowUpItem(student.id(), student.fullName(),
                            FollowUpReason.STATUS_UNCHANGED_7_DAYS,
                            Duration.between(lastChange(stale), now).toDays())));
        }
        return queue;
    }

    private InternshipApplication find(Long id) {
        return applications.findById(id)
                .orElseThrow(() -> new NotFoundException("Application " + id + " not found"));
    }

    // T05 stores the status as text, so convert it to our enum (null if unknown).
    private static ApplicationStatus statusOf(InternshipApplication application) {
        String status = application.getStatus();
        if (status == null) {
            return null;
        }
        try {
            return ApplicationStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    // Falls back to the creation time for rows saved before statusUpdatedAt existed.
    private static Instant lastChange(InternshipApplication application) {
        return application.getStatusUpdatedAt() != null
                ? application.getStatusUpdatedAt()
                : application.getCreatedAt();
    }

    // T05 stores the student id as text; a placement keeps it as a number.
    private static Long numericId(String studentId) {
        try {
            return Long.parseLong(studentId.trim());
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Student id is not numeric: " + studentId);
        }
    }
}