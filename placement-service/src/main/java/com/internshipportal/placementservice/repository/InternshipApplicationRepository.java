package com.internshipportal.placementservice.repository;

import com.internshipportal.placementservice.model.InternshipApplication;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface InternshipApplicationRepository extends JpaRepository<InternshipApplication, Long> {
    boolean existsByStudentIdAndVacancyId(String studentId, Long vacancyId);
    List<InternshipApplication> findByStudentIdOrderByCreatedAtDesc(String studentId);
    List<InternshipApplication> findByVacancyIdOrderByCreatedAtDesc(Long vacancyId);

    List<InternshipApplication> findByStudentIdIn(Collection<String> studentIds);
    List<InternshipApplication> findByStatus(String status);

    @Query("select application.vacancyId from InternshipApplication application where application.id = :id")
    Optional<Long> findVacancyIdByApplicationId(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select application from InternshipApplication application where application.id = :id")
    Optional<InternshipApplication> findByIdForReview(@Param("id") Long id);
}
