package com.internshipportal.placement_service.service;

import com.internshipportal.placement_service.client.IdentityClient;
import com.internshipportal.placement_service.exception.ForbiddenException;
import com.internshipportal.placement_service.exception.InvalidStatusTransitionException;
import com.internshipportal.placement_service.exception.NotFoundException;
import com.internshipportal.placement_service.model.Application;
import com.internshipportal.placement_service.model.OfferDecision;
import com.internshipportal.placement_service.model.Placement;
import com.internshipportal.placement_service.repository.ApplicationRepository;
import com.internshipportal.placement_service.repository.PlacementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

import static com.internshipportal.placement_service.model.ApplicationStatus.ACCEPTED;
import static com.internshipportal.placement_service.model.ApplicationStatus.CONFIRMED;
import static com.internshipportal.placement_service.model.ApplicationStatus.DECLINED;
import static com.internshipportal.placement_service.model.ApplicationStatus.OFFERED;

@Service
public class PlacementService {

    private final ApplicationRepository applications;
    private final PlacementRepository placements;
    private final IdentityClient identityClient; // used by the follow-up queue (Day 6)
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
    public Application respond(Long applicationId, Long studentId, OfferDecision decision) {
        Application application = find(applicationId);

        // Ownership is checked first so one student cannot probe another's offers.
        if (!application.getStudentId().equals(studentId)) {
            throw new ForbiddenException("You can only respond to your own offer");
        }
        if (application.getStatus() != OFFERED) {
            throw new InvalidStatusTransitionException("Only an OFFERED application can be answered");
        }

        application.setStatus(decision == OfferDecision.ACCEPT ? ACCEPTED : DECLINED);
        application.setStatusUpdatedAt(clock.instant());
        return applications.save(application);
    }

    /** A coordinator confirms an accepted offer and records the placement. */
    @Transactional
    public Placement confirm(Long applicationId, Long coordinatorId) {
        Application application = find(applicationId);

        if (application.getStatus() != ACCEPTED) {
            throw new InvalidStatusTransitionException("Only an ACCEPTED offer can be confirmed");
        }

        Instant now = clock.instant();
        application.setStatus(CONFIRMED);
        application.setStatusUpdatedAt(now);
        applications.save(application);

        return placements.save(new Placement(application.getId(), application.getStudentId(),
                application.getVacancyId(), coordinatorId, now));
    }

    @Transactional(readOnly = true)
    public List<Application> acceptedOffers() {
        return applications.findByStatus(ACCEPTED);
    }

    @Transactional(readOnly = true)
    public List<Placement> confirmedPlacements() {
        return placements.findAll();
    }

    private Application find(Long id) {
        return applications.findById(id)
                .orElseThrow(() -> new NotFoundException("Application " + id + " not found"));
    }
}