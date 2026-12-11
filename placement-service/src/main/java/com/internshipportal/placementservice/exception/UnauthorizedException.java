package com.internshipportal.placementservice.exception;

import org.springframework.http.HttpStatus;

public class UnauthorizedException extends PlacementServiceException {

    public UnauthorizedException(String message) {
        super(HttpStatus.UNAUTHORIZED, message);
    }
}
