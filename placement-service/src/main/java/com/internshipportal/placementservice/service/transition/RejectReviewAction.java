package com.internshipportal.placementservice.service.transition;

import com.internshipportal.placementservice.model.ApplicationStatus;
import org.springframework.stereotype.Component;

@Component
public class RejectReviewAction implements RecruiterReviewAction {

    @Override
    public RecruiterReviewActionType actionType() {
        return RecruiterReviewActionType.REJECT;
    }

    @Override
    public ApplicationStatus targetStatus() {
        return ApplicationStatus.REJECTED;
    }

    @Override
    public boolean supports(ApplicationStatus currentStatus) {
        return currentStatus == ApplicationStatus.SUBMITTED
                || currentStatus == ApplicationStatus.SHORTLISTED;
    }
}
