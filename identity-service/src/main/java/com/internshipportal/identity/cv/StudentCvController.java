package com.internshipportal.identity.cv;

import com.internshipportal.identity.common.CurrentUser;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/students")
public class StudentCvController {
    private final CurrentUser currentUser;
    private final StudentCvService service;
    public StudentCvController(CurrentUser currentUser, StudentCvService service) { this.currentUser = currentUser; this.service = service; }

    @PostMapping(path = "/me/cv", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public CvMetadata upload(@RequestPart("file") MultipartFile file, HttpServletRequest request) {
        long studentId = currentUser.requireStudent(request).userId();
        return service.upload(studentId, file);
    }
    @GetMapping("/me/cv")
    public ResponseEntity<Resource> downloadOwn(HttpServletRequest request) {
        long studentId = currentUser.requireStudent(request).userId();
        return download(studentId);
    }
    @GetMapping("/{studentId}/cv")
    public ResponseEntity<Resource> download(@PathVariable long studentId, HttpServletRequest request) {
        var user = currentUser.require(request);
        if (user.userId() != studentId && !service.isAuthorised(studentId, user.userId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not authorised to access this student's CV");
        }
        return download(studentId);
    }
    @PutMapping("/me/cv/authorisations/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void authorise(@PathVariable long userId, HttpServletRequest request) {
        long studentId = currentUser.requireStudent(request).userId();
        service.authorise(studentId, userId);
    }
    @DeleteMapping("/me/cv/authorisations/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revoke(@PathVariable long userId, HttpServletRequest request) {
        long studentId = currentUser.requireStudent(request).userId();
        service.revoke(studentId, userId);
    }
    private ResponseEntity<Resource> download(long studentId) {
        StudentCv cv = service.getMetadata(studentId);
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(cv.getOriginalFileName(), StandardCharsets.UTF_8).build().toString())
                .contentLength(cv.getFileSize()).body(service.getFile(studentId));
    }
}
