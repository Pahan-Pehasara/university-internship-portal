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

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    // T07: time of the last status change, used by the 7-day follow-up rule.
    @Column(name = "status_updated_at")
    private Instant statusUpdatedAt;

    @PrePersist
    protected void onCreate() {
        if (this.status == null || this.status.isBlank()) {
            this.status = "SUBMITTED";
        }
        if (this.createdAt == null) {
            this.createdAt = Instant.now();
        }
        // T07: a new application starts with its creation time.
        if (this.statusUpdatedAt == null) {
            this.statusUpdatedAt = this.createdAt;
        }
    }

    public Long getId() { return id; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public Long getVacancyId() { return vacancyId; }
    public void setVacancyId(Long vacancyId) { this.vacancyId = vacancyId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }

    // T07
    public Instant getStatusUpdatedAt() { return statusUpdatedAt; }
    public void setStatusUpdatedAt(Instant statusUpdatedAt) { this.statusUpdatedAt = statusUpdatedAt; }
}