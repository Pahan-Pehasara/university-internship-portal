package com.internshipportal.placementservice.controller;

import com.internshipportal.placementservice.client.IdentitySessionClient;
import com.internshipportal.placementservice.dto.ApplicationResponse;
import com.internshipportal.placementservice.dto.CreateApplicationRequest;
import com.internshipportal.placementservice.service.ApplicationSubmissionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationSubmissionService service;

    private final IdentitySessionClient identitySessionClient;

    public ApplicationController(
            ApplicationSubmissionService service, IdentitySessionClient identitySessionClient) {
        this.service = service;
        this.identitySessionClient = identitySessionClient;
    }

    @PostMapping
    public ResponseEntity<ApplicationResponse> submit(
            @RequestHeader(name = HttpHeaders.COOKIE, required = false) String sessionCookie,
            @Valid @RequestBody CreateApplicationRequest request) {
        String studentId = Long.toString(identitySessionClient.requireStudent(sessionCookie));
        ApplicationResponse created = service.submitApplication(studentId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/me")
    public ResponseEntity<List<ApplicationResponse>> myApplications(
            @RequestHeader(name = HttpHeaders.COOKIE, required = false) String sessionCookie) {
        String studentId = Long.toString(identitySessionClient.requireStudent(sessionCookie));
        return ResponseEntity.ok(service.getApplicationsForStudent(studentId));
    }
}
