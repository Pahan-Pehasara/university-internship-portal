package com.internshipportal.placementservice.placement;

import com.internshipportal.placementservice.model.InternshipApplication;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;

// Builds T05's InternshipApplication for tests (it has no all-fields constructor).
public final class TestData {

    private TestData() {
    }

    public static InternshipApplication application(long id, long studentId,
                                                    String status, Instant lastChange) {
        InternshipApplication application = new InternshipApplication();
        application.setStudentId(String.valueOf(studentId));
        application.setVacancyId(100 + id);
        application.setStatus(status);
        application.setStatusUpdatedAt(lastChange);
        ReflectionTestUtils.setField(application, "id", id);
        ReflectionTestUtils.setField(application, "createdAt", lastChange);
        return application;
    }
}
