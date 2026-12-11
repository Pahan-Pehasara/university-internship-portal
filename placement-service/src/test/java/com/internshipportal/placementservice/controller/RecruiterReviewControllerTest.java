package com.internshipportal.placementservice.controller;

import com.internshipportal.placementservice.model.ApplicationStatus;
import com.internshipportal.placementservice.model.InternshipApplication;
import com.internshipportal.placementservice.repository.ApplicationStatusHistoryRepository;
import com.internshipportal.placementservice.repository.InternshipApplicationRepository;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:recruiter-review-test")
@AutoConfigureMockMvc
@Transactional
class RecruiterReviewControllerTest {

    private static final Cookie OWNER_RECRUITER = new Cookie("IDENTITYSESSION", "owner-recruiter");
    private static final Cookie OTHER_RECRUITER = new Cookie("IDENTITYSESSION", "other-recruiter");
    private static final Cookie STUDENT_SESSION = new Cookie("IDENTITYSESSION", "student");

    private static volatile boolean listingsAvailable = true;
    private static final HttpServer IDENTITY = startIdentityStub();
    private static final HttpServer LISTINGS = startListingsStub();

    @Autowired
    private MockMvc mvc;

    @Autowired
    private InternshipApplicationRepository applicationRepository;

    @Autowired
    private ApplicationStatusHistoryRepository historyRepository;

    @DynamicPropertySource
    static void configureDownstreamUrls(DynamicPropertyRegistry registry) {
        registry.add("portal.identity.base-url", () -> "http://127.0.0.1:" + IDENTITY.getAddress().getPort());
        registry.add("portal.listings.base-url", () -> "http://127.0.0.1:" + LISTINGS.getAddress().getPort());
    }

    @BeforeEach
    void resetState() {
        listingsAvailable = true;
    }

    @AfterAll
    static void stopServers() {
        IDENTITY.stop(0);
        LISTINGS.stop(0);
    }

    @Test
    void ownerRecruiterCanListApplicantsShortlistAndOffer() throws Exception {
        InternshipApplication saved = applicationRepository.save(new InternshipApplication("1", 100L));

        mvc.perform(get("/api/recruiter/vacancies/100/applications").cookie(OWNER_RECRUITER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].studentId").value("1"))
                .andExpect(jsonPath("$[0].status").value("SUBMITTED"));

        mvc.perform(post("/api/recruiter/applications/" + saved.getId() + "/shortlist")
                        .cookie(OWNER_RECRUITER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"note\":\"Good CV\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SHORTLISTED"))
                .andExpect(jsonPath("$.recruiterNote").value("Good CV"));

        mvc.perform(post("/api/recruiter/applications/" + saved.getId() + "/offer")
                        .cookie(OWNER_RECRUITER)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"note\":\"Offer extended\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("OFFERED"))
                .andExpect(jsonPath("$.recruiterNote").value("Offer extended"));

        mvc.perform(get("/api/recruiter/applications/" + saved.getId() + "/history").cookie(OWNER_RECRUITER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].fromStatus").value("SUBMITTED"))
                .andExpect(jsonPath("$[0].toStatus").value("SHORTLISTED"))
                .andExpect(jsonPath("$[1].fromStatus").value("SHORTLISTED"))
                .andExpect(jsonPath("$[1].toStatus").value("OFFERED"));

        assertThat(historyRepository.findByApplicationIdOrderByCreatedAtAsc(saved.getId())).hasSize(2);
    }

    @Test
    void differentRecruiterCannotReviewOrListApplicants() throws Exception {
        InternshipApplication saved = applicationRepository.save(new InternshipApplication("1", 100L));

        mvc.perform(get("/api/recruiter/vacancies/100/applications").cookie(OTHER_RECRUITER))
                .andExpect(status().isForbidden());

        mvc.perform(post("/api/recruiter/applications/" + saved.getId() + "/shortlist")
                        .cookie(OTHER_RECRUITER))
                .andExpect(status().isForbidden());
    }

    @Test
    void studentOrUnauthenticatedUserIsRejected() throws Exception {
        InternshipApplication saved = applicationRepository.save(new InternshipApplication("1", 100L));

        mvc.perform(post("/api/recruiter/applications/" + saved.getId() + "/shortlist"))
                .andExpect(status().isUnauthorized());

        mvc.perform(post("/api/recruiter/applications/" + saved.getId() + "/shortlist")
                        .cookie(STUDENT_SESSION))
                .andExpect(status().isForbidden());
    }

    @Test
    void invalidStatusTransitionReturnsConflict() throws Exception {
        InternshipApplication saved = applicationRepository.save(new InternshipApplication("1", 100L));

        mvc.perform(post("/api/recruiter/applications/" + saved.getId() + "/offer")
                        .cookie(OWNER_RECRUITER))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        mvc.perform(post("/api/recruiter/applications/" + saved.getId() + "/reject")
                        .cookie(OWNER_RECRUITER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(ApplicationStatus.REJECTED.name()));

        mvc.perform(post("/api/recruiter/applications/" + saved.getId() + "/shortlist")
                        .cookie(OWNER_RECRUITER))
                .andExpect(status().isConflict());
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void simultaneousShortlistRequestsRecordOneTransition() throws Exception {
        long applicationId = applicationRepository.save(new InternshipApplication("1", 100L)).getId();
        CountDownLatch start = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var first = executor.submit(() -> shortlistAfterStart(applicationId, start));
            var second = executor.submit(() -> shortlistAfterStart(applicationId, start));
            start.countDown();

            assertThat(List.of(first.get(10, TimeUnit.SECONDS), second.get(10, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(200, 409);
            assertThat(historyRepository.findByApplicationIdOrderByCreatedAtAsc(applicationId)).hasSize(1);
        } finally {
            historyRepository.deleteAll(historyRepository.findByApplicationIdOrderByCreatedAtAsc(applicationId));
            applicationRepository.deleteById(applicationId);
        }
    }

    private int shortlistAfterStart(long applicationId, CountDownLatch start) throws Exception {
        if (!start.await(5, TimeUnit.SECONDS)) {
            throw new IllegalStateException("Concurrent review test did not start");
        }
        return mvc.perform(post("/api/recruiter/applications/{id}/shortlist", applicationId)
                        .cookie(OWNER_RECRUITER))
                .andReturn().getResponse().getStatus();
    }

    @Test
    void listingsServiceUnavailableReturns503() throws Exception {
        InternshipApplication saved = applicationRepository.save(new InternshipApplication("1", 100L));
        listingsAvailable = false;

        mvc.perform(post("/api/recruiter/applications/" + saved.getId() + "/shortlist")
                        .cookie(OWNER_RECRUITER))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503));
    }

    @Test
    void missingApplicationReturns404() throws Exception {
        mvc.perform(post("/api/recruiter/applications/99999/shortlist")
                        .cookie(OWNER_RECRUITER))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    private static HttpServer startIdentityStub() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/api/auth/me", exchange -> {
                String cookie = exchange.getRequestHeaders().getFirst("Cookie");
                if (cookie != null && cookie.contains("owner-recruiter")) {
                    writeJson(exchange, 200, """
                            {"userId":2,"role":"RECRUITER"}""");
                } else if (cookie != null && cookie.contains("other-recruiter")) {
                    writeJson(exchange, 200, """
                            {"userId":9,"role":"RECRUITER"}""");
                } else if (cookie != null && cookie.contains("student")) {
                    writeJson(exchange, 200, """
                            {"userId":1,"role":"STUDENT"}""");
                } else {
                    writeJson(exchange, 401, "{\"error\":\"Unauthorized\"}");
                }
            });
            server.start();
            return server;
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to start identity stub", ex);
        }
    }

    private static HttpServer startListingsStub() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/api/vacancies/", exchange -> {
                if (!listingsAvailable) {
                    writeJson(exchange, 503, "{\"error\":\"Service Unavailable\"}");
                    return;
                }
                if (exchange.getRequestURI().getPath().equals("/api/vacancies/100/eligibility")) {
                    writeJson(exchange, 200, """
                            {"vacancyId":100,"ownerId":2,"status":"PUBLISHED","deadline":"2026-12-31","eligible":true,"reason":null}""");
                } else {
                    writeJson(exchange, 404, "{\"error\":\"Not Found\"}");
                }
            });
            server.start();
            return server;
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to start listings stub", ex);
        }
    }

    private static void writeJson(HttpExchange exchange, int statusCode, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }
}
