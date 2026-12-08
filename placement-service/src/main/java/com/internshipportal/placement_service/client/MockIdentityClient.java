package com.internshipportal.placement_service.client;

import com.internshipportal.placement_service.dto.AuthUser;
import com.internshipportal.placement_service.dto.StudentSummary;
import com.internshipportal.placement_service.exception.UnauthorizedException;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.LongStream;

@Component
@Profile("mock")
public class MockIdentityClient implements IdentityClient {

    // Local testing only: the cookie value looks like STUDENT-5 or COORDINATOR-9.
    @Override
    public AuthUser getCurrentUser(String sessionCookie) {
        try {
            String[] parts = sessionCookie.split("-");
            long id = Long.parseLong(parts[1]);
            return new AuthUser(id, "user" + id + "@uni.test", parts[0].toUpperCase());
        } catch (RuntimeException e) {
            throw new UnauthorizedException("Mock cookie must look like STUDENT-5 or COORDINATOR-9");
        }
    }

    @Override
    public List<StudentSummary> getStudents(String sessionCookie) {
        return LongStream.rangeClosed(1, 8)
                .mapToObj(i -> new StudentSummary(i, "Student " + i, "student" + i + "@uni.test"))
                .toList();
    }
}