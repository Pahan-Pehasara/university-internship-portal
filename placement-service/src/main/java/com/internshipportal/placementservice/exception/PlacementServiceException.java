package com.internshipportal.placementservice.exception;

import org.springframework.http.HttpStatus;

public abstract class PlacementServiceException extends RuntimeException {

    private final HttpStatus status;

    protected PlacementServiceException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    protected PlacementServiceException(HttpStatus status, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
