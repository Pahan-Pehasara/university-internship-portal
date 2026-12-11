package com.internshipportal.placementservice.placement.controller;

import com.internshipportal.placementservice.placement.dto.ApplicationResponse;
import com.internshipportal.placementservice.placement.dto.FollowUpItem;
import com.internshipportal.placementservice.placement.dto.OfferResponseRequest;
import com.internshipportal.placementservice.placement.model.Placement;
import com.internshipportal.placementservice.placement.security.CurrentUser;
import com.internshipportal.placementservice.placement.service.PlacementService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/placements")
public class PlacementController {

    private static final String STUDENT = "STUDENT";
    private static final String COORDINATOR = "COORDINATOR";

    private final PlacementService service;
    private final CurrentUser currentUser;

    public PlacementController(PlacementService service, CurrentUser currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }

    /** Student accepts or declines their own offer. */
    @PatchMapping("/offers/{applicationId}/response")
    public ApplicationResponse respond(@PathVariable Long applicationId,
                                       @Valid @RequestBody OfferResponseRequest request) {
        currentUser.requireRole(STUDENT);
        return ApplicationResponse.from(
                service.respond(applicationId, currentUser.id(), request.decision()));
    }

    /** Coordinator confirms an accepted offer. */
    @PostMapping("/{applicationId}/confirm")
    public Placement confirm(@PathVariable Long applicationId) {
        currentUser.requireRole(COORDINATOR);
        return service.confirm(applicationId, currentUser.id());
    }

    /** Coordinator screen: accepted offers waiting for confirmation. */
    @GetMapping("/accepted")
    public List<ApplicationResponse> accepted() {
        currentUser.requireRole(COORDINATOR);
        return service.acceptedOffers().stream().map(ApplicationResponse::from).toList();
    }

    /** Coordinator screen: confirmed placements. */
    @GetMapping("/confirmed")
    public List<Placement> confirmed() {
        currentUser.requireRole(COORDINATOR);
        return service.confirmedPlacements();
    }

    /** Coordinator screen: students who need a follow-up, each with a reason. */
    @GetMapping("/follow-up")
    public List<FollowUpItem> followUp() {
        currentUser.requireRole(COORDINATOR);
        return service.followUp(currentUser.sessionCookie());
    }
}
