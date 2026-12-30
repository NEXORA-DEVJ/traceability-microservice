package com.pragma.traceability_microservice.domain.exception;

public abstract class InvalidDataException extends RuntimeException {

    protected InvalidDataException(String message) {
        super(message);
    }
}