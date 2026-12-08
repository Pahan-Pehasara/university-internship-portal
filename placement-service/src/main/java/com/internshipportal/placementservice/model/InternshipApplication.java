package com.internshipportal.placementservice.model;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * Represents a student's application to an internship vacancy.
 * Enforces one application per (studentId, vacancyId) at the database level.
 */
@Entity
@Table(
    name = "internship_applications",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_student_vacancy", columnNames = {"student_id", "vacancy_id"})
    }
)
public class InternshipApplication extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "vacancy_id", nullable = false)
    private Long vacancyId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private ApplicationStatus status = ApplicationStatus.SUBMITTED;

    @Column(name = "recruiter_note", length = 500)
    private String recruiterNote;

    @Column(name = "status_updated_at", nullable = false)
    private Instant statusUpdatedAt;

    protected InternshipApplication() {
    }

    public InternshipApplication(Long studentId, Long vacancyId) {
        this.studentId = studentId;
        this.vacancyId = vacancyId;
        this.status = ApplicationStatus.SUBMITTED;
        this.statusUpdatedAt = Instant.now();
    }

    @PrePersist
    protected void initializeStatusDefaults() {
        if (this.status == null) {
            this.status = ApplicationStatus.SUBMITTED;
        }
        if (this.statusUpdatedAt == null) {
            this.statusUpdatedAt = Instant.now();
        }
    }

    /**
     * Encapsulated domain transition method used by review actions.
     */
    public void applyStatusTransition(ApplicationStatus nextStatus, String note) {
        this.status = nextStatus;
        this.recruiterNote = note;
        this.statusUpdatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Long getStudentId() {
        return studentId;
    }

    public Long getVacancyId() {
        return vacancyId;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public String getRecruiterNote() {
        return recruiterNote;
    }

    public Instant getStatusUpdatedAt() {
        return statusUpdatedAt;
    }
}
