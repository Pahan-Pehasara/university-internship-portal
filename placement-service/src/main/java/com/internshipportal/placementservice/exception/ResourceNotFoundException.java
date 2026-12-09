package com.internshipportal.placementservice.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends PlacementServiceException {

    public ResourceNotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, message);
    }
}
