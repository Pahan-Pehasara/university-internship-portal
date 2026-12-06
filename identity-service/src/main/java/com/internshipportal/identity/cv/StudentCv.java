package com.internshipportal.identity.cv;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "student_cvs")
public class StudentCv {
    @Id private Long studentId;
    @Column(nullable = false, length = 255) private String originalFileName;
    @Column(nullable = false, length = 80) private String storedFileName;
    @Column(nullable = false, length = 100) private String contentType;
    @Column(nullable = false) private long fileSize;
    @Column(nullable = false) private Instant uploadedAt;
    @ElementCollection
    @CollectionTable(name = "student_cv_authorisations", joinColumns = @JoinColumn(name = "student_id"))
    @Column(name = "authorised_user_id", nullable = false)
    private Set<Long> authorisedUserIds = new HashSet<>();
    protected StudentCv() {}
    public StudentCv(Long studentId, String originalFileName, String storedFileName, long fileSize) {
        this.studentId = studentId; this.originalFileName = originalFileName;
        this.storedFileName = storedFileName; this.contentType = "application/pdf";
        this.fileSize = fileSize; this.uploadedAt = Instant.now();
    }
    public Long getStudentId() { return studentId; }
    public String getOriginalFileName() { return originalFileName; }
    public String getStoredFileName() { return storedFileName; }
    public String getContentType() { return contentType; }
    public long getFileSize() { return fileSize; }
    public Instant getUploadedAt() { return uploadedAt; }
    public Set<Long> getAuthorisedUserIds() { return Set.copyOf(authorisedUserIds); }
    public void authorise(long userId) { authorisedUserIds.add(userId); }
    public void revoke(long userId) { authorisedUserIds.remove(userId); }
    public boolean canBeAccessedBy(long userId) { return authorisedUserIds.contains(userId); }
}
