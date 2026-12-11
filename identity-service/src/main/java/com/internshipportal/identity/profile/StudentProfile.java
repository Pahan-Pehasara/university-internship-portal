package com.internshipportal.identity.profile;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "student_profiles")
public class StudentProfile {
    @Id
    private Long studentId;
    @Column(nullable = false, length = 120)
    private String programme;
    @Column(nullable = false, length = 120)
    private String phone;
    @Column(nullable = false, length = 254)
    private String contactEmail;
    @ElementCollection
    @CollectionTable(name = "student_profile_skills", joinColumns = @JoinColumn(name = "student_id"))
    @Column(name = "skill", nullable = false, length = 60)
    private List<String> skills = new ArrayList<>();

    protected StudentProfile() {}
    public StudentProfile(Long studentId, String programme, List<String> skills, String phone, String contactEmail) {
        this.studentId = studentId; update(programme, skills, phone, contactEmail);
    }
    public void update(String programme, List<String> skills, String phone, String contactEmail) {
        this.programme = programme; this.skills.clear(); this.skills.addAll(skills);
        this.phone = phone; this.contactEmail = contactEmail;
    }
    public Long getStudentId() { return studentId; }
    public String getProgramme() { return programme; }
    public List<String> getSkills() { return List.copyOf(skills); }
    public String getPhone() { return phone; }
    public String getContactEmail() { return contactEmail; }
}
