package com.internshipportal.placementservice.exception;

import org.springframework.http.HttpStatus;

public class InvalidStatusTransitionException extends PlacementServiceException {

    public InvalidStatusTransitionException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}
