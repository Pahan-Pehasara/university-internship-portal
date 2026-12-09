package com.internshipportal.placementservice.exception;

import org.springframework.http.HttpStatus;

public class ForbiddenException extends PlacementServiceException {

    public ForbiddenException(String message) {
        super(HttpStatus.FORBIDDEN, message);
    }
}
