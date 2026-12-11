package com.internshipportal.placementservice.service.transition;

import com.internshipportal.placementservice.model.ApplicationStatus;
import org.springframework.stereotype.Component;

@Component
public class OfferReviewAction implements RecruiterReviewAction {

    @Override
    public RecruiterReviewActionType actionType() {
        return RecruiterReviewActionType.OFFER;
    }

    @Override
    public ApplicationStatus targetStatus() {
        return ApplicationStatus.OFFERED;
    }

    @Override
    public boolean supports(ApplicationStatus currentStatus) {
        return currentStatus == ApplicationStatus.SHORTLISTED;
    }
}
