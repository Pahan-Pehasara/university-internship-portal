package com.internshipportal.identity.profile;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class StudentProfileService {
    private final StudentProfileRepository repository;
    public StudentProfileService(StudentProfileRepository repository) { this.repository = repository; }
    @Transactional(readOnly = true)
    public StudentProfile get(long studentId) { return repository.findById(studentId).orElse(null); }
    @Transactional
    public StudentProfile save(long studentId, ProfileRequest request) {
        List<String> cleanSkills = request.skills().stream().map(String::trim).distinct().toList();
        StudentProfile profile = repository.findById(studentId).orElseGet(() ->
                new StudentProfile(studentId, request.programme().trim(), cleanSkills, request.phone().trim(), request.contactEmail().trim()));
        profile.update(request.programme().trim(), cleanSkills, request.phone().trim(), request.contactEmail().trim());
        return repository.save(profile);
    }
}
