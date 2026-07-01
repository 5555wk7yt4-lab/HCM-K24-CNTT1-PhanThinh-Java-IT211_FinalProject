package com.courtbooking.exception;

import org.springframework.http.HttpStatus;

public class CloudStorageException extends AppException {

    public CloudStorageException(String message) {
        super(message, HttpStatus.SERVICE_UNAVAILABLE);
    }
}
