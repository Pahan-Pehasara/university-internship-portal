package com.internshipportal.placementservice.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(
    name = "internship_applications",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_student_vacancy", columnNames = {"student_id", "vacancy_id"})
    }
)
public class InternshipApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private String studentId;

    @Column(name = "vacancy_id", nullable = false)
    private Long vacancyId;

    @Column(name = "status", nullable = false, length = 32)
    private String status;

    @Column(name = "recruiter_note", length = 500)
    private String recruiterNote;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "status_updated_at")
    private Instant statusUpdatedAt;

    public InternshipApplication() {
    }

    public InternshipApplication(String studentId, Long vacancyId) {
        this.studentId = studentId;
        this.vacancyId = vacancyId;
        this.status = ApplicationStatus.SUBMITTED.name();
        this.statusUpdatedAt = Instant.now();
    }

    @PrePersist
    protected void onCreate() {
        if (this.status == null || this.status.isBlank()) {
            this.status = ApplicationStatus.SUBMITTED.name();
        }
        Instant now = Instant.now();
        if (this.createdAt == null) {
            this.createdAt = now;
        }
        if (this.statusUpdatedAt == null) {
            this.statusUpdatedAt = now;
        }
    }

    public ApplicationStatus getStatusEnum() {
        return ApplicationStatus.valueOf(this.status);
    }

    public void applyStatusTransition(ApplicationStatus nextStatus, String note) {
        this.status = nextStatus.name();
        this.recruiterNote = note;
        this.statusUpdatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public Long getVacancyId() { return vacancyId; }
    public void setVacancyId(Long vacancyId) { this.vacancyId = vacancyId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRecruiterNote() { return recruiterNote; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getStatusUpdatedAt() { return statusUpdatedAt; }
    public void setStatusUpdatedAt(Instant statusUpdatedAt) { this.statusUpdatedAt = statusUpdatedAt; }
}
