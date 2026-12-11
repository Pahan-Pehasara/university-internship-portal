package com.internshipportal.placementservice.exception;

import org.springframework.http.HttpStatus;

public class ExternalServiceUnavailableException extends PlacementServiceException {

    public ExternalServiceUnavailableException(String message, Throwable cause) {
        super(HttpStatus.SERVICE_UNAVAILABLE, message, cause);
    }

    public ExternalServiceUnavailableException(String message) {
        super(HttpStatus.SERVICE_UNAVAILABLE, message);
    }
}
