package com.internshipportal.placementservice.service.transition;

import com.internshipportal.placementservice.model.ApplicationStatus;
import org.springframework.stereotype.Component;

@Component
public class ShortlistReviewAction implements RecruiterReviewAction {

    @Override
    public RecruiterReviewActionType actionType() {
        return RecruiterReviewActionType.SHORTLIST;
    }

    @Override
    public ApplicationStatus targetStatus() {
        return ApplicationStatus.SHORTLISTED;
    }

    @Override
    public boolean supports(ApplicationStatus currentStatus) {
        return currentStatus == ApplicationStatus.SUBMITTED;
    }
}
