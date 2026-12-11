package com.internshipportal.identity.profile;

import com.internshipportal.identity.common.CurrentUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/students/me/profile")
public class StudentProfileController {
    private final CurrentUser currentUser;
    private final StudentProfileService service;
    public StudentProfileController(CurrentUser currentUser, StudentProfileService service) { this.currentUser = currentUser; this.service = service; }
    @GetMapping
    public StudentProfile get(HttpServletRequest request) {
        long id = currentUser.requireStudent(request).userId();
        StudentProfile profile = service.get(id);
        if (profile == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Student profile has not been created yet");
        return profile;
    }
    @PutMapping
    public StudentProfile update(@Valid @RequestBody ProfileRequest body, HttpServletRequest request) {
        long id = currentUser.requireStudent(request).userId();
        return service.save(id, body);
    }
}
