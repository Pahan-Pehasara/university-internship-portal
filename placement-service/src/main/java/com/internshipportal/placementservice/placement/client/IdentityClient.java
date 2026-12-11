package com.internshipportal.placementservice.placement.client;

import com.internshipportal.placementservice.placement.dto.AuthUser;
import com.internshipportal.placementservice.placement.dto.StudentSummary;

import java.util.List;

public interface IdentityClient {

    AuthUser getCurrentUser(String sessionCookie);

    List<StudentSummary> getStudents(String sessionCookie);
}
