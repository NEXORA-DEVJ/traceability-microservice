package com.pragma.traceability_microservice.domain.exception;

public abstract class ResourceNotFoundException extends DomainException {

    protected ResourceNotFoundException(String message) {
        super(message);
    }
}