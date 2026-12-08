package com.internshipportal.placement_service.client;

import com.internshipportal.placement_service.dto.AuthUser;
import com.internshipportal.placement_service.dto.StudentSummary;

import java.util.List;

public interface IdentityClient {

    AuthUser getCurrentUser(String sessionCookie);

    List<StudentSummary> getStudents(String sessionCookie);
}