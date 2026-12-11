package com.internshipportal.placementservice.placement.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "placements")
public class Placement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long applicationId;

    @Column(nullable = false)
    private Long studentId;

    @Column(nullable = false)
    private Long vacancyId;

    @Column(nullable = false)
    private Long confirmedBy;

    @Column(nullable = false)
    private Instant confirmedAt;

    protected Placement() {}

    public Placement(Long applicationId, Long studentId, Long vacancyId,
                     Long confirmedBy, Instant confirmedAt) {
        this.applicationId = applicationId;
        this.studentId = studentId;
        this.vacancyId = vacancyId;
        this.confirmedBy = confirmedBy;
        this.confirmedAt = confirmedAt;
    }

    public Long getId() { return id; }
    public Long getApplicationId() { return applicationId; }
    public Long getStudentId() { return studentId; }
    public Long getVacancyId() { return vacancyId; }
    public Long getConfirmedBy() { return confirmedBy; }
    public Instant getConfirmedAt() { return confirmedAt; }
}
