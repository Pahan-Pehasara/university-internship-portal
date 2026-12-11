package com.internshipportal.listings.controller;

import com.internshipportal.listings.model.VacancyStatus;
import com.internshipportal.listings.repository.VacancyRepository;
import com.jayway.jsonpath.JsonPath;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:vacancy-management-test")
@AutoConfigureMockMvc
@Transactional
class VacancyManagementControllerTest {

    private static final String VACANCIES = "/api/vacancies";
    private static final Cookie OWNER_SESSION = new Cookie("IDENTITYSESSION", "owner");
    private static final String API_KEY = UUID.randomUUID().toString();
    private static volatile IdentityReply approvalReply;
    private static final HttpServer IDENTITY = startIdentityStub();

    @Autowired
    private MockMvc mvc;

    @Autowired
    private VacancyRepository vacancies;

    @DynamicPropertySource
    static void configureIdentity(DynamicPropertyRegistry properties) {
        properties.add("portal.identity.base-url", () -> "http://127.0.0.1:" + IDENTITY.getAddress().getPort());
        properties.add("PORTAL_LISTINGS_API_KEY", () -> API_KEY);
    }

    @BeforeEach
    void resetApprovalReply() {
        approvalReply = new IdentityReply(500, "");
    }

    @AfterAll
    static void stopIdentity() {
        IDENTITY.stop(0);
    }

    @Test
    void pendingRecruiterCannotPublishAnOwnedDraft() throws Exception {
        setApprovalStatus("PENDING");
        long draftId = createDraft();

        mvc.perform(post(VACANCIES + "/{id}/publish", draftId).cookie(OWNER_SESSION))
                .andExpect(status().isForbidden());

        assertThat(vacancies.findById(draftId).orElseThrow().getStatus()).isEqualTo(VacancyStatus.DRAFT);
    }

    @ParameterizedTest
    @ValueSource(ints = {401, 500})
    void failedApprovalLookupLeavesTheVacancyAsDraft(int identityStatus) throws Exception {
        approvalReply = new IdentityReply(identityStatus, "");
        long draftId = createDraft();

        mvc.perform(post(VACANCIES + "/{id}/publish", draftId).cookie(OWNER_SESSION))
                .andExpect(status().isServiceUnavailable());

        assertThat(vacancies.findById(draftId).orElseThrow().getStatus()).isEqualTo(VacancyStatus.DRAFT);
    }

    @Test
    void invalidIdentitySessionReturnsUnauthorized() throws Exception {
        mvc.perform(post(VACANCIES)
                        .cookie(new Cookie("IDENTITYSESSION", "expired"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vacancyRequest("Software Intern")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void identitySessionLookupFailureReturnsServiceUnavailable() throws Exception {
        mvc.perform(post(VACANCIES)
                        .cookie(new Cookie("IDENTITYSESSION", "unavailable"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vacancyRequest("Software Intern")))
                .andExpect(status().isServiceUnavailable());
    }

    @Test
    void ownVacanciesEndpointUsesTheSignedInRecruiter() throws Exception {
        long draftId = createDraft();
        mvc.perform(get(VACANCIES + "/me").cookie(OWNER_SESSION))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(draftId))
                .andExpect(jsonPath("$[0].status").value("DRAFT"));
        mvc.perform(get(VACANCIES + "/me").cookie(new Cookie("IDENTITYSESSION", "other-recruiter")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
        mvc.perform(get(VACANCIES + "/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void overlongTitleReturnsAFieldError() throws Exception {
        mvc.perform(post(VACANCIES).cookie(OWNER_SESSION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vacancyRequest("A".repeat(256))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.title").value("Title cannot exceed 255 characters"));
    }

    @Test
    void recruiterCannotEditAnotherRecruitersDraft() throws Exception {
        long draftId = createDraft();

        mvc.perform(put(VACANCIES + "/{id}", draftId)
                        .cookie(new Cookie("IDENTITYSESSION", "other-recruiter"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vacancyRequest("Changed Title")))
                .andExpect(status().isNotFound());

        assertThat(vacancies.findById(draftId).orElseThrow().getTitle()).isEqualTo("Software Intern");
    }

    @ParameterizedTest
    @CsvSource({"'', Java, Colombo", "Software Intern, '', Colombo", "Software Intern, Java, ''"})
    void blankRequiredFieldsAreRejected(String title, String skills, String location) throws Exception {
        mvc.perform(post(VACANCIES).cookie(OWNER_SESSION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vacancyRequest(title, skills, location, LocalDate.now().plusDays(7))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void pastDeadlineIsRejected() throws Exception {
        mvc.perform(post(VACANCIES).cookie(OWNER_SESSION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vacancyRequest("Software Intern", "Java", "Colombo", LocalDate.now().minusDays(1))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.applicationDeadline").exists());
    }

    @Test
    void approvedRecruiterCanCreateEditPublishAndCloseAVacancy() throws Exception {
        setApprovalStatus("APPROVED");
        long draftId = createDraft();

        mvc.perform(put(VACANCIES + "/{id}", draftId).cookie(OWNER_SESSION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vacancyRequest("Backend Intern")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Backend Intern"))
                .andExpect(jsonPath("$.status").value("DRAFT"));

        mvc.perform(post(VACANCIES + "/{id}/publish", draftId).cookie(OWNER_SESSION))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PUBLISHED"));

        mvc.perform(post(VACANCIES + "/{id}/close", draftId).cookie(OWNER_SESSION))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));

        assertThat(vacancies.findById(draftId).orElseThrow().getStatus()).isEqualTo(VacancyStatus.CLOSED);
    }

    private long createDraft() throws Exception {
        String response = mvc.perform(post(VACANCIES).cookie(OWNER_SESSION)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vacancyRequest("Software Intern")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ownerId").value(2))
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andReturn().getResponse().getContentAsString();
        Number id = JsonPath.read(response, "$.id");
        return id.longValue();
    }

    private String vacancyRequest(String title) {
        return vacancyRequest(title, "Java", "Colombo", LocalDate.now().plusDays(7));
    }

    private String vacancyRequest(String title, String skills, String location, LocalDate deadline) {
        return """
                {"title":"%s","requiredSkills":"%s","location":"%s",
                 "workMode":"HYBRID","applicationDeadline":"%s"}
                """.formatted(title, skills, location, deadline);
    }

    private void setApprovalStatus(String status) {
        approvalReply = new IdentityReply(200, """
                {"userId":2,"recruiterApprovalStatus":"%s"}
                """.formatted(status));
    }

    private static HttpServer startIdentityStub() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/api/auth/me", exchange -> {
                String cookie = exchange.getRequestHeaders().getFirst(HttpHeaders.COOKIE);
                IdentityReply reply = switch (cookie == null ? "" : cookie) {
                    case "IDENTITYSESSION=owner" -> recruiterSession(2);
                    case "IDENTITYSESSION=other-recruiter" -> recruiterSession(3);
                    case "IDENTITYSESSION=unavailable" -> new IdentityReply(500, "");
                    default -> new IdentityReply(401, "");
                };
                sendReply(exchange, reply);
            });
            server.createContext("/api/auth/recruiters/2/approval-status", exchange -> {
                String suppliedKey = exchange.getRequestHeaders().getFirst("X-Listings-Api-Key");
                sendReply(exchange, API_KEY.equals(suppliedKey) ? approvalReply : new IdentityReply(401, ""));
            });
            server.start();
            return server;
        } catch (IOException exception) {
            throw new IllegalStateException("Could not start the Identity test server", exception);
        }
    }

    private static IdentityReply recruiterSession(int userId) {
        return new IdentityReply(200, """
                {"userId":%d,"email":"recruiter@example.com","role":"RECRUITER",
                 "recruiterApprovalStatus":"PENDING"}
                """.formatted(userId));
    }

    private static void sendReply(HttpExchange exchange, IdentityReply reply) throws IOException {
        try (exchange) {
            if (reply.body().isEmpty()) {
                exchange.sendResponseHeaders(reply.status(), -1);
                return;
            }

            byte[] body = reply.body().getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
            exchange.sendResponseHeaders(reply.status(), body.length);
            exchange.getResponseBody().write(body);
        }
    }

    private record IdentityReply(int status, String body) {
    }
}
