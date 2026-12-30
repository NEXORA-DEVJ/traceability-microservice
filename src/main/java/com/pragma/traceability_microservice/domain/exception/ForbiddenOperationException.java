package com.pragma.traceability_microservice.domain.exception;

public abstract class ForbiddenOperationException extends RuntimeException {

    protected ForbiddenOperationException(String message) {
        super(message);
    }
}