package com.pragma.traceability_microservice.domain.exception;

public class NotOrderClientException extends ForbiddenOperationException {

    public NotOrderClientException(String message) {
        super(message);
    }
}