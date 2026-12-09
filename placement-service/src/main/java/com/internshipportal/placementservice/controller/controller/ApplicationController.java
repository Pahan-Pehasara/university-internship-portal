package com.internshipportal.placementservice.controller;

import com.internshipportal.placementservice.dto.ApplicationResponse;
import com.internshipportal.placementservice.dto.CreateApplicationRequest;
import com.internshipportal.placementservice.service.ApplicationSubmissionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationSubmissionService service;

    public ApplicationController(ApplicationSubmissionService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ApplicationResponse> submit(
            @RequestHeader(name = "X-Student-Id", required = false, defaultValue = "student-1") String studentId,
            @Valid @RequestBody CreateApplicationRequest request) {
        ApplicationResponse created = service.submitApplication(studentId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/me")
    public ResponseEntity<List<ApplicationResponse>> myApplications(
            @RequestHeader(name = "X-Student-Id", required = false, defaultValue = "student-1") String studentId) {
        return ResponseEntity.ok(service.getApplicationsForStudent(studentId));
    }
}