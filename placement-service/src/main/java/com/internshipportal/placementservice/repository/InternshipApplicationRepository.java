package com.internshipportal.placementservice.repository;

import com.internshipportal.placementservice.model.InternshipApplication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InternshipApplicationRepository extends JpaRepository<InternshipApplication, Long> {
    boolean existsByStudentIdAndVacancyId(String studentId, Long vacancyId);
    List<InternshipApplication> findByStudentIdOrderByCreatedAtDesc(String studentId);
    List<InternshipApplication> findByVacancyIdOrderByCreatedAtDesc(Long vacancyId);
}
