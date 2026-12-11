package com.internshipportal.placement_service.repository;

import com.internshipportal.placementservice.model.InternshipApplication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

// Own repository for T05's table, so T05's repository file stays untouched.
public interface ApplicationRepository extends JpaRepository<InternshipApplication, Long> {
    List<InternshipApplication> findByStudentIdIn(Collection<String> studentIds);
    List<InternshipApplication> findByStatus(String status);
}