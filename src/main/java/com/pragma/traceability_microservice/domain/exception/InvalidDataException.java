package com.pragma.traceability_microservice.domain.exception;

public abstract class InvalidDataException extends DomainException {

    protected InvalidDataException(String message) {
        super(message);
    }
}