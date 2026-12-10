package com.internshipportal.placementservice.service.transition;

import com.internshipportal.placementservice.exception.InvalidStatusTransitionException;
import com.internshipportal.placementservice.model.ApplicationStatus;

/**
 * Strategy interface for recruiter-initiated application status transitions.
 */
public interface RecruiterReviewAction {

    RecruiterReviewActionType actionType();

    ApplicationStatus targetStatus();

    boolean supports(ApplicationStatus currentStatus);

    default void validate(ApplicationStatus currentStatus) {
        if (!supports(currentStatus)) {
            throw new InvalidStatusTransitionException(
                    "Cannot perform " + actionType() + " when application status is " + currentStatus);
        }
    }
}
