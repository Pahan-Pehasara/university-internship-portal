package com.internshipportal.placement_service.controller;

import com.internshipportal.placement_service.TestData;
import com.internshipportal.placement_service.client.IdentityClient;
import com.internshipportal.placement_service.dto.AuthUser;
import com.internshipportal.placement_service.dto.FollowUpItem;
import com.internshipportal.placement_service.exception.InvalidStatusTransitionException;
import com.internshipportal.placement_service.exception.ServiceUnavailableException;
import com.internshipportal.placement_service.exception.UnauthorizedException;
import com.internshipportal.placement_service.model.FollowUpReason;
import com.internshipportal.placement_service.model.OfferDecision;
import com.internshipportal.placement_service.model.Placement;
import com.internshipportal.placement_service.security.CurrentUser;
import com.internshipportal.placement_service.service.PlacementService;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import com.internshipportal.placementservice.PlacementServiceApplication;
import org.springframework.test.context.ContextConfiguration;
import com.internshipportal.placement_service.exception.PlacementExceptionHandler;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = PlacementController.class)
@ContextConfiguration(classes = PlacementServiceApplication.class)
@Import({CurrentUser.class, PlacementController.class, PlacementExceptionHandler.class})
class PlacementControllerTest {

    private static final String COOKIE_VALUE = "abc";
    private static final String ACCEPT_BODY = "{\"decision\":\"ACCEPT\"}";

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private PlacementService service;

    @MockitoBean
    private IdentityClient identityClient;

    private Cookie session() {
        return new Cookie("IDENTITYSESSION", COOKIE_VALUE);
    }

    private void signInAs(long userId, String role) {
        when(identityClient.getCurrentUser(COOKIE_VALUE))
                .thenReturn(new AuthUser(userId, "user" + userId + "@uni.test", role));
    }

    // ---------- student responds to an offer ----------

    @Test
    void studentAcceptsOwnOffer() throws Exception {
        signInAs(5, "STUDENT");
        when(service.respond(1L, 5L, OfferDecision.ACCEPT))
                .thenReturn(TestData.application(1, 5, "ACCEPTED", Instant.now()));

        mvc.perform(patch("/api/placements/offers/1/response")
                        .cookie(session())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ACCEPT_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));
    }

    @Test
    void coordinatorCannotRespondToAnOffer() throws Exception {
        signInAs(9, "COORDINATOR");

        mvc.perform(patch("/api/placements/offers/1/response")
                        .cookie(session())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ACCEPT_BODY))
                .andExpect(status().isForbidden());
        verify(service, never()).respond(anyLong(), anyLong(), any());
    }

    @Test
    void invalidDecisionIsBadRequest() throws Exception {
        signInAs(5, "STUDENT");

        mvc.perform(patch("/api/placements/offers/1/response")
                        .cookie(session())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"decision\":\"MAYBE\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void missingDecisionIsBadRequest() throws Exception {
        signInAs(5, "STUDENT");

        mvc.perform(patch("/api/placements/offers/1/response")
                        .cookie(session())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    // ---------- coordinator confirms ----------

    @Test
    void coordinatorCanConfirm() throws Exception {
        signInAs(9, "COORDINATOR");
        when(service.confirm(1L, 9L))
                .thenReturn(new Placement(1L, 5L, 101L, 9L, Instant.now()));

        mvc.perform(post("/api/placements/1/confirm").cookie(session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(5))
                .andExpect(jsonPath("$.confirmedBy").value(9));
    }

    @Test
    void studentCannotConfirm() throws Exception {
        signInAs(5, "STUDENT");

        mvc.perform(post("/api/placements/1/confirm").cookie(session()))
                .andExpect(status().isForbidden());
        verify(service, never()).confirm(anyLong(), anyLong());
    }

    @Test
    void confirmingAnOfferThatIsNotAcceptedIsConflict() throws Exception {
        signInAs(9, "COORDINATOR");
        when(service.confirm(1L, 9L))
                .thenThrow(new InvalidStatusTransitionException("Only an ACCEPTED offer can be confirmed"));

        mvc.perform(post("/api/placements/1/confirm").cookie(session()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Only an ACCEPTED offer can be confirmed"));
    }

    // ---------- coordinator lists ----------

    @Test
    void coordinatorSeesAcceptedOffers() throws Exception {
        signInAs(9, "COORDINATOR");
        when(service.acceptedOffers())
                .thenReturn(List.of(TestData.application(1, 5, "ACCEPTED", Instant.now())));

        mvc.perform(get("/api/placements/accepted").cookie(session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentId").value("5"));
    }

    @Test
    void coordinatorSeesConfirmedPlacements() throws Exception {
        signInAs(9, "COORDINATOR");
        when(service.confirmedPlacements())
                .thenReturn(List.of(new Placement(1L, 5L, 101L, 9L, Instant.now())));

        mvc.perform(get("/api/placements/confirmed").cookie(session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentId").value(5));
    }

    // ---------- follow-up queue ----------

    @Test
    void coordinatorSeesFollowUpQueueWithReasons() throws Exception {
        signInAs(9, "COORDINATOR");
        when(service.followUp(COOKIE_VALUE)).thenReturn(List.of(
                new FollowUpItem(1L, "Student 1", FollowUpReason.NEVER_APPLIED, null),
                new FollowUpItem(2L, "Student 2", FollowUpReason.STATUS_UNCHANGED_7_DAYS, 10L)));

        mvc.perform(get("/api/placements/follow-up").cookie(session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].reason").value("NEVER_APPLIED"))
                .andExpect(jsonPath("$[1].reason").value("STATUS_UNCHANGED_7_DAYS"))
                .andExpect(jsonPath("$[1].daysUnchanged").value(10));
    }

    @Test
    void studentCannotSeeFollowUpQueue() throws Exception {
        signInAs(5, "STUDENT");

        mvc.perform(get("/api/placements/follow-up").cookie(session()))
                .andExpect(status().isForbidden());
    }

    @Test
    void identityDownGives503() throws Exception {
        signInAs(9, "COORDINATOR");
        when(service.followUp(COOKIE_VALUE))
                .thenThrow(new ServiceUnavailableException("Identity service is unavailable. Try again later."));

        mvc.perform(get("/api/placements/follow-up").cookie(session()))
                .andExpect(status().isServiceUnavailable());
    }

    // ---------- not signed in ----------

    @Test
    void missingSessionCookieIsUnauthorized() throws Exception {
        mvc.perform(get("/api/placements/follow-up"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void invalidSessionIsUnauthorized() throws Exception {
        when(identityClient.getCurrentUser(COOKIE_VALUE))
                .thenThrow(new UnauthorizedException("Session is invalid or expired"));

        mvc.perform(get("/api/placements/follow-up").cookie(session()))
                .andExpect(status().isUnauthorized());
    }
}