package com.internshipportal.placement_service.repository;

import com.internshipportal.placement_service.model.Application;
import com.internshipportal.placement_service.model.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByStudentIdIn(Collection<Long> studentIds);
    List<Application> findByStatus(ApplicationStatus status);
}