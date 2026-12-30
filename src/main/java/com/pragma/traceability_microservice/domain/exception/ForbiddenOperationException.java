package com.pragma.traceability_microservice.domain.exception;

public abstract class ForbiddenOperationException extends DomainException {

    protected ForbiddenOperationException(String message) {
        super(message);
    }
}