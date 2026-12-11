package com.internshipportal.identity.cv;
import java.time.Instant;
public record CvMetadata(long studentId, String fileName, String contentType, long sizeBytes, Instant uploadedAt) {
    public static CvMetadata from(StudentCv cv) { return new CvMetadata(cv.getStudentId(), cv.getOriginalFileName(), cv.getContentType(), cv.getFileSize(), cv.getUploadedAt()); }
}
