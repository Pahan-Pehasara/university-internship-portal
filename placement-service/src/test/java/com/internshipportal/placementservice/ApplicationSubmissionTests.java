package com.internshipportal.placementservice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import com.internshipportal.placementservice.model.InternshipApplication;
import com.internshipportal.placementservice.repository.InternshipApplicationRepository;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.RestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.jpa.show-sql=false")
class ApplicationSubmissionTests {
    private static final HttpServer DEPENDENCIES = startDependencies();

    @LocalServerPort
    private int port;

    @Autowired
    private InternshipApplicationRepository repository;

    private RestClient client;

    @DynamicPropertySource
    static void configureDependencies(DynamicPropertyRegistry properties) {
        String origin = "http://127.0.0.1:" + DEPENDENCIES.getAddress().getPort();
        properties.add("portal.identity.base-url", () -> origin);
        properties.add("listings.service.base-url", () -> origin);
    }

    @BeforeEach
    void setUp() {
        client = RestClient.create("http://127.0.0.1:" + port);
        repository.deleteAll();
    }

    @AfterAll
    static void stopDependencies() {
        DEPENDENCIES.stop(0);
    }

    @Test
    void placementHealthIsUp() {
        var response = client.get().uri("/actuator/health")
                .retrieve().body(String.class);

        assertThat(response).contains("\"status\":\"UP\"");
    }

    @Test
    void eligibleApplicationIsSavedAndVisibleOnlyToItsStudent() {
        assertThat(submit("student-a", 1)).isEqualTo(HttpStatus.CREATED.value());

        assertThat(list("student-a")).contains("\"studentId\":\"1\"", "\"status\":\"SUBMITTED\"");
        assertThat(list("student-b")).isEqualTo("[]");
        assertThat(repository.count()).isEqualTo(1);
    }

    @Test
    void requiresAValidStudentSessionForBothEndpoints() {
        assertThat(submit(null, 1)).isEqualTo(HttpStatus.UNAUTHORIZED.value());
        assertThat(submit("expired", 1)).isEqualTo(HttpStatus.UNAUTHORIZED.value());
        assertThat(submit("recruiter", 1)).isEqualTo(HttpStatus.FORBIDDEN.value());
        assertThat(submit("identity-unavailable", 1)).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE.value());
        int unsignedListStatus = client.get().uri("/api/applications/me")
                .exchange((request, response) -> response.getStatusCode().value());
        assertThat(unsignedListStatus).isEqualTo(HttpStatus.UNAUTHORIZED.value());
        assertThat(repository.count()).isZero();
    }

    @Test
    void duplicateRequestsReturnConflictAndTheDatabaseEnforcesUniqueness() {
        assertThat(submit("student-a", 1)).isEqualTo(HttpStatus.CREATED.value());
        assertThat(submit("student-a", 1)).isEqualTo(HttpStatus.CONFLICT.value());
        assertThat(submit("student-b", 1)).isEqualTo(HttpStatus.CREATED.value());

        var duplicate = new InternshipApplication();
        duplicate.setStudentId("1");
        duplicate.setVacancyId(1L);
        assertThatThrownBy(() -> repository.saveAndFlush(duplicate))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThat(repository.count()).isEqualTo(2);
    }

    @Test
    void closedAndMissingVacanciesAreRejectedWithoutSaving() {
        assertThat(submit("student-a", 2)).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(submit("student-a", 3)).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(repository.count()).isZero();
    }

    @Test
    void unavailableOrMalformedListingsResponseLeavesNoRecord() {
        assertThat(submit("student-a", 4)).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE.value());
        assertThat(submit("student-a", 5)).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE.value());
        assertThat(repository.count()).isZero();
    }

    private int submit(String session, long vacancyId) {
        var request = client.post().uri("/api/applications").body(Map.of("vacancyId", vacancyId));
        if (session != null) {
            request.header(HttpHeaders.COOKIE, "IDENTITYSESSION=" + session);
        }
        return request.exchange((outbound, response) -> response.getStatusCode().value());
    }

    private String list(String session) {
        return client.get().uri("/api/applications/me")
                .header(HttpHeaders.COOKIE, "IDENTITYSESSION=" + session)
                .retrieve().body(String.class);
    }

    private static HttpServer startDependencies() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/api/auth/me", exchange -> {
                String cookie = exchange.getRequestHeaders().getFirst(HttpHeaders.COOKIE);
                switch (cookie == null ? "" : cookie) {
                    case "IDENTITYSESSION=student-a" -> json(exchange, 200,
                            "{\"userId\":1,\"email\":\"student-a@example.test\",\"role\":\"STUDENT\",\"recruiterApprovalStatus\":null}");
                    case "IDENTITYSESSION=student-b" -> json(exchange, 200, "{\"userId\":2,\"role\":\"STUDENT\"}");
                    case "IDENTITYSESSION=recruiter" -> json(exchange, 200, "{\"userId\":3,\"role\":\"RECRUITER\"}");
                    case "IDENTITYSESSION=identity-unavailable" -> json(exchange, 503, "{}");
                    default -> json(exchange, 401, "{}");
                }
            });
            server.createContext("/api/vacancies", exchange -> {
                switch (exchange.getRequestURI().getPath()) {
                    case "/api/vacancies/1/eligibility" -> json(exchange, 200,
                            "{\"vacancyId\":1,\"eligible\":true,\"status\":\"PUBLISHED\"}");
                    case "/api/vacancies/2/eligibility" -> json(exchange, 200,
                            "{\"vacancyId\":2,\"eligible\":false,\"status\":\"CLOSED\"}");
                    case "/api/vacancies/3/eligibility" -> json(exchange, 404, "{}");
                    case "/api/vacancies/5/eligibility" -> json(exchange, 200, "{}");
                    default -> json(exchange, 503, "{}");
                }
            });
            server.start();
            return server;
        } catch (IOException exception) {
            throw new IllegalStateException("Could not start test dependencies", exception);
        }
    }

    private static void json(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set(HttpHeaders.CONTENT_TYPE, "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        try (var output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }
}
